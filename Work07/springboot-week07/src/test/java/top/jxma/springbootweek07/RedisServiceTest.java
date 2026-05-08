package top.jxma.springbootweek07;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import top.jxma.springbootweek07.entity.Address;
import top.jxma.springbootweek07.entity.User;

import java.util.Objects;

@SpringBootTest
@Slf4j
public class RedisServiceTest {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 测试 StringRedisTemplate 模板的基本操作
     */
    @Test
    public void testConnection() throws Exception {
        // 测试字符串操作
        stringRedisTemplate.opsForValue().set("hello", "world");
        stringRedisTemplate.opsForValue().set("code:13900001111", "1234");
        stringRedisTemplate.opsForValue().set("code:13900002222", "8899");

        // 取值
        String value = stringRedisTemplate.opsForValue().get("hello");
        log.info("Redis 字符串测试结果: {}", value);
        String code = stringRedisTemplate.opsForValue().get("code:13900001111");
        log.info("code:13900001111 验证码测试结果: {}", code);
        String code2 = stringRedisTemplate.opsForValue().get("code:13900002222");
        log.info("13900002222 验证码测试结果: {}", code2);
    }

    /**
     * 测试 RedisTemplate 模板的基本操作
     */
    @Test
    public void testRedisTemplate() throws Exception {
        // 测试字符串操作
        redisTemplate.opsForValue().set("code:13900003333", "0000");
        String code = Objects.requireNonNull(redisTemplate.opsForValue().get("code:13900003333")).toString();
        log.info("13900003333 验证码测试结果: {}", code);

        // 测试对象操作
        User user = new User();
        user.setId(1L);
        user.setName("张三");
        user.setAge(25);
        user.setEmail("zhangsan@example.com");

        log.info("objectTest: 存储用户对象: {}", user);

        redisTemplate.opsForValue().set("user:001", user);

        User user2 = (User) redisTemplate.opsForValue().get("user:001");
        log.info("objectTest: 读取用户对象: {}", user2);
        log.info("objectTest: 用户名: {}, 年龄: {}, 邮箱: {}", user2.getName(), user2.getAge(), user2.getEmail());
    }
}
