# Redis 场景案例：点赞、统计、排行

## 1. 案例目标

本案例仿照短信验证码案例的组织方式，继续使用 `StringRedisTemplate` 操作 Redis，围绕帖子业务实现三个常见场景：

- 点赞：同一个用户对同一帖子只能点赞一次，可以取消点赞，并能实时得到点赞数。
- 统计：记录帖子的访问次数 PV、独立访问用户数 UV。
- 排行：按照浏览和点赞形成热度分，生成帖子热度排行榜。

短信验证码案例使用 Redis String 存储验证码，并通过 TTL 控制有效期。本案例重点练习 Redis Set、String、ZSet 三类结构在真实业务中的组合使用。

## 2. Redis 数据结构设计

| 场景 | Redis 类型 | key 规则 | 说明 |
| --- | --- | --- | --- |
| 点赞用户集合 | Set | `week07:scene:post:{postId}:like-users` | 使用 `SADD` 去重，`SREM` 取消点赞，`SCARD` 统计点赞数，`SISMEMBER` 判断是否已点赞 |
| 帖子浏览量 PV | String | `week07:scene:post:{postId}:pv` | 使用 `INCR` 原子自增，适合高频计数 |
| 独立访客 UV | Set | `week07:scene:post:{postId}:uv-users` | 把访问用户 id 放入集合，`SCARD` 即 UV |
| 热度排行 | ZSet | `week07:scene:post:rank` | member 为帖子 id，score 为热度分；浏览 +1，点赞 +10 |

## 3. 接口设计

| 方法 | 路径 | 功能 |
| --- | --- | --- |
| `POST` | `/api/redis-scenes/demo-data` | 初始化演示数据 |
| `DELETE` | `/api/redis-scenes/demo-data` | 清空本案例 Redis 数据 |
| `POST` | `/api/redis-scenes/posts/{postId}/likes/{userId}` | 点赞 |
| `DELETE` | `/api/redis-scenes/posts/{postId}/likes/{userId}` | 取消点赞 |
| `GET` | `/api/redis-scenes/posts/{postId}/likes/{userId}` | 查询用户是否点赞 |
| `POST` | `/api/redis-scenes/posts/{postId}/views` | 记录一次浏览，body 示例：`{"userId":"user-9"}` |
| `GET` | `/api/redis-scenes/posts/{postId}/statistics` | 查询 PV、UV、点赞数、热度分 |
| `GET` | `/api/redis-scenes/posts/rank?size=5` | 查询热度排行榜 |

## 4. 实现思路

### 4.1 点赞

点赞接口把用户 id 写入 Set：

```java
Long added = stringRedisTemplate.opsForSet().add(key, userId);
```

Redis Set 天然不允许重复 member，因此同一个用户重复点赞不会让点赞数重复增加。只有 `added == 1` 时，才给排行榜热度分增加 10 分。

取消点赞使用 `SREM`，只有真实移除了 member，才把排行榜分数减 10。

### 4.2 统计

浏览统计分为 PV 和 UV：

- PV：每次浏览都执行 `INCR`，记录访问次数。
- UV：把用户 id 放入 Set，同一用户多次访问只算一个独立访客。

```java
stringRedisTemplate.opsForValue().increment(SceneRedisKey.postPv(postId));
stringRedisTemplate.opsForSet().add(SceneRedisKey.postUvUsers(postId), userId);
```

### 4.3 排行

排行榜使用 ZSet：

- member：帖子 id。
- score：热度分。
- 规则：浏览 +1，点赞 +10，取消点赞 -10。

查询排行榜时使用 `reverseRangeWithScores`，按 score 从高到低返回。

## 5. 效果演示结果

编译后启动应用到 `18080` 端口，并执行接口联调，结果如下：

### 初始化演示数据

```json
{
  "code": 0,
  "message": "success",
  "data": {
    "postCount": 3,
    "rankTop": [
      { "rankNo": 1, "postId": 1001, "score": 38.0 },
      { "rankNo": 2, "postId": 1003, "score": 32.0 },
      { "rankNo": 3, "postId": 1002, "score": 15.0 }
    ]
  }
}
```

### 浏览并点赞帖子 1004

浏览一次后：

```json
{
  "postId": 1004,
  "pv": 1,
  "uv": 1,
  "likeCount": 0,
  "rankScore": 1.0
}
```

点赞后：

```json
{
  "postId": 1004,
  "pv": 1,
  "uv": 1,
  "likeCount": 1,
  "rankScore": 11.0
}
```

排行榜前 5：

```json
[
  { "rankNo": 1, "postId": 1001, "score": 38.0 },
  { "rankNo": 2, "postId": 1003, "score": 32.0 },
  { "rankNo": 3, "postId": 1002, "score": 15.0 },
  { "rankNo": 4, "postId": 1004, "score": 11.0 }
]
```

## 6. 关键代码位置

- `src/main/java/top/jxma/springbootweek07/scene/SceneRedisKey.java`
- `src/main/java/top/jxma/springbootweek07/scene/RedisScenePostService.java`
- `src/main/java/top/jxma/springbootweek07/scene/RedisScenePostController.java`
- `src/main/java/top/jxma/springbootweek07/scene/dto/`

## 7. 小结

本案例中，Redis 不只是缓存字符串，还可以承担高频业务状态的快速读写：

- Set 很适合处理“是否做过某件事”的去重场景，例如点赞、收藏、签到、UV。
- String 的 `INCR` 是简单可靠的计数器，适合 PV、库存扣减前置计数等场景。
- ZSet 可以在写入时维护分数，在读取时直接得到排行，适合热榜、积分榜、销量榜。
- 实际项目中要统一规划 key 前缀，避免不同业务互相污染；演示数据可以用统一前缀批量清理。
