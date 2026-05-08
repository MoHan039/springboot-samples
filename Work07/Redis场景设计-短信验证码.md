# Redis 应用场景设计：短信验证码

## 一、功能描述

### 1.1 业务目标

用户在「登录 / 找回密码」等流程中输入手机号后，系统向该号码发送一条短数字验证码；用户在同一页面输入收到的验证码，服务端校验通过后允许进入下一步业务（如设置新密码、完成登录）。

### 1.2 功能要点

| 要点 | 说明 |
|------|------|
| 生成与发送 | 服务端生成短时有效的数字串（本项目为 **6 位** 数字），通过短信网关下发；**真正发短信**属于渠道能力，Redis 只负责**服务端存什么、存多久**。 |
| 存储与过期 | 验证码在几分钟内有效，过期后无论对错均视为无效，由 Redis **TTL 自动清理**。 |
| 校验 | 用户提交**手机号 + 验证码**，服务端从 Redis 取出比对；**校验成功即删除**该 key，实现一次性使用。 |
| 安全与合规（扩展） | 限流、错误次数锁定、生产环境**不向前端回传**明文验证码等，见后文「可选增强」；`SendCodeResponse.codePlain` 仅用于**联调/课堂演示**。 |

## 二、设计思路

### 2.1 数据类型选取

- 每个「手机号 → 当前有效验证码」一对一，用**一个 key、一个 String 值**即可。
- 生命周期短，适合 `SET ... EX`（本项目通过 `RedisUtil.set(key, value, ttl, timeUnit)`），无需独立定时任务。
- 验证成功后**删除 key** 即可表达「已消费」。

不选用 Hash / List 类型的原因：无多字段结构、无队列顺序需求，String 最简单。

### 2.2 Key 设计

- **前缀常量**：`SmsRedisKey.PREFIX` = `week08:sms:code:`
- **完整 key**：`SmsRedisKey.ofPhone(phone)` → `week08:sms:code:{11位手机号}`
- 同一手机号再次获取验证码时，**新码覆盖旧码**（同一 key 上再次 `set`）。

### 2.3 值与时间

| 项目 | 实现 |
|------|------|
| 值 | 6 位数字字符串，由 `String.format("%06d", random)` 生成 |
| 有效时间 | `SmsVerifyCodeService.DEFAULT_TTL_SECONDS` = **300 秒**（5 分钟） |

### 2.4 与整体架构的关系

```
[客户端] → [SmsVerifyCodeController] → [SmsVerifyCodeService] → Redis（String + TTL）
              ↓
         [生产环境可接] 短信网关
```

## 三、实现方法

### 3.1 工程中的类与包

| 说明 | 路径 |
|------|------|
| Redis Key 工具 | `src/main/java/top/mqxu/week08/sms/SmsRedisKey.java` |
| 业务服务 | `src/main/java/top/mqxu/week08/sms/SmsVerifyCodeService.java` |
| HTTP 接口 | `src/main/java/top/mqxu/week08/sms/SmsVerifyCodeController.java` |
| 入参/出参 DTO | `src/main/java/top/mqxu/week08/sms/dto/*.java` |
| 底层 Redis 封装 | `src/main/java/top/mqxu/week08/util/RedisUtil.java` |
| Redis 与序列化 | `src/main/java/top/mqxu/week08/config/RedisConfig.java` |

### 3.2 Redis 操作（`SmsVerifyCodeService`）

| 步骤 | 方法/说明 |
|------|-----------|
| 发码写入 | `redisUtil.set(key, code, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS)` |
| 读取比对 | `redisUtil.get(key)`，与入参 `code` 做 `String.equals` |
| 成功删除 | `redisUtil.delete(key)`，防止重复使用 |

对应源码：`SmsVerifyCodeService#sendCode`、`#validateCode`。

### 3.3 HTTP 接口

**Controller 基础路径**：`/api/sms`（类上加注解 `@RequestMapping`）

| 方法 | 路径 | 请求体 | 成功响应（`ApiResult`） |
|------|------|--------|-------------------------|
| `POST` | `/api/sms/verify-codes` | `SendCodeRequest`：`{ "phone": "1xxxxxxxxxx" }` | `data` 为 `SendCodeResponse`：含 `phone`、`ttlSeconds`、**联调用** `codePlain` |
| `POST` | `/api/sms/verify-codes/validate` | `ValidateCodeRequest`：`{ "phone", "code" }` | 成功：`200`，`data.valid = true`；业务失败：`422`，`code=422`，`message=验证码错误或已过期` |
| 参数非法 | — | Bean Validation 不通过 | `400`，`code=400`，`message` 为校验提示（由 `SmsVerifyCodeController` 内 `MethodArgumentNotValidException` 处理） |

**说明**：

- `server.port` 以 `application.yml` 为准
- 联调时完整 URL 示例：`http://localhost:{port}/api/sms/verify-codes`

### 3.4 请求/响应 JSON 示例

**发码**

```http
POST /api/sms/verify-codes
Content-Type: application/json

{"phone":"13800138000"}
```

**成功响应（节选）**

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "phone": "13800138000",
    "ttlSeconds": 300,
    "codePlain": "123456"
  }
}
```

**校验**

```http
POST /api/sms/verify-codes/validate
Content-Type: application/json

{"phone":"13800138000","code":"123456"}
```

**校验成功（节选）**

```json
{
  "code": 0,
  "message": "success",
  "data": { "valid": true }
}
```

**校验失败（短信码错误或已过期，节选）**

```json
{
  "code": 422,
  "message": "验证码错误或已过期",
  "data": null
}
```

### 3.5 与 `RedisUtil` 的依赖关系

短信模块仅依赖 `RedisUtil` 的 String 能力：`set`（带过期）、`get`、`delete`。详见 [RedisUtil 使用场景与说明](./RedisUtil使用场景与说明.md) 中「3. String」。

### 3.6 可选增强

| 方向 | 做法 |
|------|------|
| 防刷 | 对同一手机号或 IP 使用 `increment` + 短 TTL 做发送频率限制 |
| 连续输错 | 使用 Hash/String 记录错误次数，超阈值后临时锁定该手机号 key |
| 生产安全 | 删除 `SendCodeResponse.codePlain` 字段；发码后仅由短信触达用户 |
| 多实例 | 多应用实例共连同一 Redis 即可，无需同步 |

## 四、小结

短信验证码场景使用 **Redis String + TTL** 即可实现「按手机号隔离、短期有效、校验后一次性消费」。

## 五、完整源码

### 5.1 `SmsRedisKey.java`

```java
package top.mqxu.week08.sms;

/**
 * 短信验证码在 Redis 中的 key 规则
 */
public final class SmsRedisKey {

    public static final String PREFIX = "week08:sms:code:";

    private SmsRedisKey() {
    }

    public static String ofPhone(String phone) {
        return PREFIX + phone;
    }
}
```

### 5.2 DTO（`top.mqxu.week08.sms.dto`）

#### **`ApiResult.java`**

```java
package top.mqxu.week08.sms.dto;

/**
 * 统一 JSON 包装
 */
public record ApiResult<T>(int code, String message, T data) {

    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(0, "success", data);
    }

    public static <T> ApiResult<T> error(int code, String message) {
        return new ApiResult<>(code, message, null);
    }
}
```

#### **`SendCodeRequest.java`**

```java
package top.mqxu.week08.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SendCodeRequest(
        @NotBlank
        @Pattern(regexp = "^1\\d{10}$", message = "请输入 11 位国内手机号")
        String phone
) {
}
```

#### **`SendCodeResponse.java`**

```java
package top.mqxu.week08.sms.dto;

/**
 * 联调/演示可返回 codePlain，正式环境应调用短信通道且不返回验证码明文。
 */
public record SendCodeResponse(
        String phone,
        int ttlSeconds,
        String codePlain
) {
}
```

#### **`ValidateCodeRequest.java`**

```java
package top.mqxu.week08.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ValidateCodeRequest(
        @NotBlank
        @Pattern(regexp = "^1\\d{10}$")
        String phone,
        @NotBlank
        @Size(min = 4, max = 8)
        String code
) {
}
```

#### **`ValidateCodeView.java`**

```java
package top.mqxu.week08.sms.dto;

public record ValidateCodeView(
        boolean valid
) {
}
```

### 5.3 `SmsVerifyCodeService.java`

```java
package top.mqxu.week08.sms;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.mqxu.week08.sms.dto.SendCodeResponse;
import top.mqxu.week08.util.RedisUtil;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码：使用 Redis String 存验证码，并设置过期时间，校验成功即删 key。
 * <p>
 * 设计说明与 HTTP 约定见项目文档：{@code docs/Redis场景设计-短信验证码.md}。
 */
@Service
@RequiredArgsConstructor
public class SmsVerifyCodeService {

    /** 验证码有效时间（秒） */
    public static final int DEFAULT_TTL_SECONDS = 5 * 60;

    private final RedisUtil redisUtil;

    /**
     * 生成验证码并写入 Redis。生产环境应在调用短信平台发送后或发送成功后再落库/写缓存，此处为模拟发短信
     */
    public SendCodeResponse sendCode(String phone) {
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        String key = SmsRedisKey.ofPhone(phone);
        redisUtil.set(key, code, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
        return new SendCodeResponse(phone, DEFAULT_TTL_SECONDS, code);
    }

    /**
     * 验证码正确则返回 true 并删除 key；错误或未过期/不存在则返回 false
     */
    public boolean validateCode(String phone, String input) {
        String key = SmsRedisKey.ofPhone(phone);
        Object raw = redisUtil.get(key);
        if (raw == null) {
            return false;
        }
        String cached = Objects.toString(raw, "");
        if (cached.isEmpty() || !cached.equals(input)) {
            return false;
        }
        redisUtil.delete(key);
        return true;
    }
}
```

### 5.4 `SmsVerifyCodeController.java`

```java
package top.mqxu.week08.sms;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import top.mqxu.week08.sms.dto.*;

import java.util.stream.Collectors;

/**
 * 短信验证码 HTTP 接口
 * <p>发码：POST /api/sms/verify-codes
 * <p>校验：POST /api/sms/verify-codes/validate
 */
@RestController
@RequestMapping("/api/sms")
@RequiredArgsConstructor
public class SmsVerifyCodeController {

    private final SmsVerifyCodeService smsVerifyCodeService;

    @PostMapping("/verify-codes")
    public ApiResult<SendCodeResponse> send(
            @RequestBody @Valid SendCodeRequest request) {
        return ApiResult.success(smsVerifyCodeService.sendCode(request.phone()));
    }

    @PostMapping("/verify-codes/validate")
    public ResponseEntity<ApiResult<ValidateCodeView>> validate(
            @RequestBody @Valid ValidateCodeRequest request) {
        if (!smsVerifyCodeService.validateCode(request.phone(), request.code())) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(ApiResult.error(422, "验证码错误或已过期"));
        }
        return ResponseEntity.ok(ApiResult.success(new ValidateCodeView(true)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResult<Void> onValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ApiResult.error(400, msg.isEmpty() ? "参数不合法" : msg);
    }
}
```

### 5.5 `RedisConfig.java`（Redis 序列化配置）

```java
package top.mqxu.week08.config;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Redis配置类,配置RedisTemplate和自定义序列化器
 *
 * @author mqxu
 */
@Configuration
public class RedisConfig {

    /**
     * 配置 RedisTemplate
     * 使用 FastJson2 作为序列化器，提高性能并保证序列化的可读性
     *
     * @param factory Redis 连接工厂
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        // 设置key的序列化器为String序列化器，这样Redis中的key就是可读的字符串形式
        template.setKeySerializer(RedisSerializer.string());
        // 设置Hash类型的key序列化器为String序列化器
        template.setHashKeySerializer(RedisSerializer.string());
        // 创建FastJson2序列化器实例
        FastJsonRedisSerializer<Object> serializer = new FastJsonRedisSerializer<>(Object.class);
        // 设置value的序列化器为FastJson2序列化器，支持Java对象与JSON的高效转换
        template.setValueSerializer(serializer);
        // 设置Hash类型的value序列化器
        template.setHashValueSerializer(serializer);
        // 设置Redis连接工厂
        template.setConnectionFactory(factory);
        return template;
    }

    /**
     * FastJson2 Redis序列化器
     * 使用FastJson2进行对象的序列化和反序列化
     * 相比默认的JDK序列化器，具有更好的性能和可读性
     *
     * @param <T> 序列化的对象类型
     */
    record FastJsonRedisSerializer<T>(Class<T> clazz) implements RedisSerializer<T> {
        /**
         * 默认字符集：UTF-8
         */
        public static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;

        /**
         * 序列化：将Java对象转换为字节数组
         *
         * @param t 要序列化的对象
         * @return 序列化后的字节数组
         * @throws SerializationException 序列化异常
         */
        @Override
        public byte[] serialize(T t) throws SerializationException {
            if (null == t) {
                return new byte[0];
            }
            // 使用FastJson2将对象转为JSON字符串
            // WriteClassName特性会在JSON中包含类名信息，便于反序列化时确定类型
            return JSON.toJSONString(t, JSONWriter.Feature.WriteClassName).getBytes(DEFAULT_CHARSET);
        }

        /**
         * 反序列化：将字节数组转换为Java对象
         *
         * @param bytes 要反序列化的字节数组
         * @return 反序列化后的Java对象
         * @throws SerializationException 反序列化异常
         */
        @Override
        public T deserialize(byte[] bytes) throws SerializationException {
            if (null == bytes || bytes.length == 0) {
                return null;
            }
            // 将字节数组转换为字符串
            String str = new String(bytes, DEFAULT_CHARSET);
            // 使用FastJson2将JSON字符串转换为Java对象
            return JSON.parseObject(str, clazz);
        }
    }
}
```

### 5.6 `RedisUtil.java`（工具类）

> 短信主要使用 `set` / `get` / `delete` 等 String 与 Key 能力

```java
package top.mqxu.week08.util;

import com.alibaba.fastjson2.JSON;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 基于 RedisTemplate<String, Object> 提供了便捷的常用 Redis 操作方法
 * <p>
 * 主要特性
 * 序列化支持
 * 配合 RedisConfig 中的 FastJson2 序列化器
 * 支持 Java 对象与 JSON 的高效转换
 * 提供泛型方法自动处理类型转换
 * <p>
 * 五大数据类型操作
 * String（字符串）：set/get/increment/decrement/expire 等
 * Hash（哈希）：hSet/hGet/hGetAll/hDelete 等
 * List（列表）：lLeftPush/lRightPush/lRange/lPop 等
 * Set（集合）：sAdd/sMembers/sIsMember/sRemove 等
 * ZSet（有序集合）：zAdd/zRange/zRevRange/zScore 等
 * 通用操作
 * key 管理：删除、过期时间设置、存在性判断、模式匹配查询
 * 批量操作：批量删除、批量读取
 * <p>
 * 设计亮点
 * 智能类型转换：泛型方法先检查类型是否匹配，不匹配则通过 JSON 二次转换
 * 空值安全：所有方法都有 null 检查和边界处理
 * Component 注解：可直接注入到其他服务中使用
 * Lombok 简化：使用 @RequiredArgsConstructor 自动生成构造函数
 * <p>
 * 适用场景
 * 验证码存储、用户会话管理、排行榜、缓存、消息队列、购物车等各类 Redis 应用场景。
 * <p>
 * 文档：{@code docs/RedisUtil使用场景与说明.md}；短信验证码落地见 {@code docs/Redis场景设计-短信验证码.md}（{@code top.mqxu.week08.sms}）。
 *
 * @author mqxu
 */
@Getter
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;


    /**
     * 判断 key 是否存在
     *
     * @param key 键
     * @return true/false
     */
    public Boolean hasKey(String key) {
        return redisTemplate.hasKey(key);
    }

    /**
     * 删除 key
     *
     * @param key 键
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 批量删除 key
     *
     * @param keys 键
     */
    public void delete(String... keys) {
        if (keys == null || keys.length == 0) {
            return;
        }
        redisTemplate.delete(List.of(keys));
    }

    /**
     * 批量删除 key
     *
     * @param keys 键
     */
    public void delete(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        redisTemplate.delete(keys);
    }


    /**
     * 获取 key 列表
     *
     * @param pattern 匹配模式
     * @return 匹配的 key 列表
     */
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    /**
     * 设置 key 过期时间
     *
     * @param key     键
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return true/false
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return redisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获取 key 过期时间
     *
     * @param key 键
     * @return 过期时间
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    /**
     * 获取 key 过期时间
     *
     * @param key  键
     * @param unit 时间单位
     * @return 过期时间
     */
    public Long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }


    /**
     * 写入 key
     *
     * @param key   键
     * @param value 值
     */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 写入 key
     *
     * @param key     键
     * @param value   值
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }


    /**
     * 写入 key，如果 key 不存在则写入
     *
     * @param key   键
     * @param value 值
     * @return true/false
     */
    public Boolean setIfAbsent(String key, Object value) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value));
    }

    /**
     * 写入 key，如果 key 不存在则写入
     *
     * @param key     键
     * @param value   值
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return true/false
     */
    public Boolean setIfAbsent(String key, Object value, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit));
    }

    /**
     * 读取 key
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }


    /**
     * 读取 key
     *
     * @param key   键
     * @param clazz 值类型
     * @return 值
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        Object raw = redisTemplate.opsForValue().get(key);
        if (raw == null) {
            return null;
        }
        if (clazz.isInstance(raw)) {
            return (T) raw;
        }
        return JSON.parseObject(JSON.toJSONString(raw), clazz);
    }

    /**
     * 批量读取 key
     *
     * @param keys 键
     * @return 值
     */
    public List<Object> multiGet(Collection<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return List.of();
        }
        return redisTemplate.opsForValue().multiGet(keys);
    }

    /**
     * 获取并设置 key
     *
     * @param key   键
     * @param value 值
     * @return 原值
     */
    public Object getAndSet(String key, Object value) {
        return redisTemplate.opsForValue().getAndSet(key, value);
    }


    /**
     * 自增
     *
     * @param key 键
     * @return 自增后的值
     */
    public Long increment(String key) {
        return redisTemplate.opsForValue().increment(key);
    }

    /**
     * 自增
     *
     * @param key   键
     * @param delta 增量
     * @return 自增后的值
     */
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 减少 key
     *
     * @param key 键
     * @return 减少后的值
     */
    public Long decrement(String key) {
        return redisTemplate.opsForValue().decrement(key);
    }

    /**
     * 减少 key
     *
     * @param key   键
     * @param delta 减少量
     * @return 减少后的值
     */
    public Long decrement(String key, long delta) {
        return redisTemplate.opsForValue().decrement(key, delta);
    }


    /**
     * 写入 key
     *
     * @param key   键
     * @param field 字段
     * @param value 值
     */
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * 写入 key
     *
     * @param key 键
     * @param map 键值对
     */
    public void hSetAll(String key, Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return;
        }
        redisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 读取 key
     *
     * @param key   键
     * @param field 字段
     * @return 值
     */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }


    /**
     * 读取 key
     *
     * @param key   键
     * @param field 字段
     * @param clazz 值类型
     * @return 值
     */
    @SuppressWarnings("unchecked")
    public <T> T hGet(String key, String field, Class<T> clazz) {
        Object raw = redisTemplate.opsForHash().get(key, field);
        if (raw == null) {
            return null;
        }
        if (clazz.isInstance(raw)) {
            return (T) raw;
        }
        return JSON.parseObject(JSON.toJSONString(raw), clazz);
    }

    /**
     * 批量读取 key
     *
     * @param key 键
     * @return 值
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 删除 key
     *
     * @param key    键
     * @param fields 字段
     */
    public void hDelete(String key, String... fields) {
        if (fields == null || fields.length == 0) {
            return;
        }
        redisTemplate.opsForHash().delete(key, (Object[]) fields);
    }

    /**
     * 判断 key 是否存在
     *
     * @param key   键
     * @param field 字段
     * @return true/false
     */
    public Boolean hHasKey(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }


    /**
     * 写入 key
     *
     * @param key   键
     * @param value 值
     * @return 索引
     */
    public Long lLeftPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 批量写入 key
     *
     * @param key    键
     * @param values 值
     * @return 索引
     */
    public Long lLeftPushAll(String key, Object... values) {
        if (values == null || values.length == 0) {
            return 0L;
        }
        return redisTemplate.opsForList().leftPushAll(key, values);
    }

    /**
     * 写入 key
     *
     * @param key   键
     * @param value 值
     * @return 索引
     */
    public Long lRightPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 批量写入 key
     *
     * @param key    键
     * @param values 值
     * @return 索引
     */
    public Long lRightPushAll(String key, Object... values) {
        if (values == null || values.length == 0) {
            return 0L;
        }
        return redisTemplate.opsForList().rightPushAll(key, values);
    }

    /**
     * 读取 key
     *
     * @param key   键
     * @param start 开始索引
     * @param end   结束索引
     * @return 值
     */
    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /**
     * 获取 key 的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    /**
     * 读取 key
     *
     * @param key 键
     * @return 值
     */
    public Object lLeftPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }


    /**
     * 读取 key
     *
     * @param key 键
     * @return 值
     */
    public Object lRightPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }

    /**
     * 批量写入 key
     *
     * @param key     键
     * @param members 成员
     * @return 添加的个数
     */
    public Long sAdd(String key, Object... members) {
        if (members == null || members.length == 0) {
            return 0L;
        }
        return redisTemplate.opsForSet().add(key, members);
    }

    /**
     * 读取 key
     *
     * @param key 键
     * @return 值
     */
    public Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 判断 key 是否包含 member
     *
     * @param key    键
     * @param member 成员
     * @return true/false
     */
    public Boolean sIsMember(String key, Object member) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, member));
    }

    /**
     * 删除 key
     *
     * @param key     键
     * @param members 删除的成员
     * @return 删除的个数
     */
    public Long sRemove(String key, Object... members) {
        if (members == null || members.length == 0) {
            return 0L;
        }
        return redisTemplate.opsForSet().remove(key, members);
    }

    /**
     * 获取 key 的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }


    /**
     * 写入 key
     *
     * @param key   键
     * @param value 值
     * @param score 分数
     * @return true/false
     */
    public Boolean zAdd(String key, Object value, double score) {
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
    }

    /**
     * 批量写入 key
     *
     * @param key    键
     * @param tuples 键值对
     * @return 添加的个数
     */
    public Long zAdd(String key, Set<ZSetOperations.TypedTuple<Object>> tuples) {
        if (tuples == null || tuples.isEmpty()) {
            return 0L;
        }
        return redisTemplate.opsForZSet().add(key, tuples);
    }

    /**
     * 读取 key
     *
     * @param key   键
     * @param start 开始索引
     * @param end   结束索引
     * @return 值
     */
    public Set<Object> zRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().range(key, start, end);
    }

    /**
     * 读取 key
     *
     * @param key   键
     * @param start 开始索引
     * @param end   结束索引
     * @return 值
     */
    public Set<ZSetOperations.TypedTuple<Object>> zRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().rangeWithScores(key, start, end);
    }

    /**
     * 按 score 从大到小取成员（排行榜常用）
     */
    public Set<Object> zRevRange(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRange(key, start, end);
    }

    /**
     * 按 score 从大到小取成员及分数
     */
    public Set<ZSetOperations.TypedTuple<Object>> zRevRangeWithScores(String key, long start, long end) {
        return redisTemplate.opsForZSet().reverseRangeWithScores(key, start, end);
    }

    /**
     * 读取 key
     *
     * @param key 键
     * @param min 最小分数
     * @param max 最大分数
     * @return 值
     */
    public Set<Object> zRangeByScore(String key, double min, double max) {
        return redisTemplate.opsForZSet().rangeByScore(key, min, max);
    }

    /**
     * 删除 key
     *
     * @param key    键
     * @param values 删除的成员
     * @return 删除的个数
     */
    public Long zRemove(String key, Object... values) {
        if (values == null || values.length == 0) {
            return 0L;
        }
        return redisTemplate.opsForZSet().remove(key, values);
    }

    /**
     * 获取 key 的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long zSize(String key) {
        return redisTemplate.opsForZSet().zCard(key);
    }

    /**
     * 获取 key 的分数
     *
     * @param key   键
     * @param value 值
     * @return 分数
     */
    public Double zScore(String key, Object value) {
        return redisTemplate.opsForZSet().score(key, value);
    }
}

```

### 5.7 `application.yml`

```yaml
spring:
  # Redis 配置
  data:
    redis:
      # Redis 服务器地址
      host: localhost
      # Redis 服务器端口
      port: 6379
      # 连接密码（如果设置了密码）
      password: abc123
      # 连接超时时间（毫秒）
      timeout: 5000ms
      # 数据库索引（0-15，默认为0）
      database: 0
      # 连接池配置（使用 Lettuce）
      lettuce:
        pool:
          # 连接池最大连接数
          max-active: 200
          # 连接池最大阻塞等待时间（负数表示没有限制）
          max-wait: -1ms
          # 连接池中的最大空闲连接
          max-idle: 10
          # 连接池中的最小空闲连接
          min-idle: 0
          # 空闲连接检测周期
          time-between-eviction-runs: 60s

server:
  port: 8888
```
