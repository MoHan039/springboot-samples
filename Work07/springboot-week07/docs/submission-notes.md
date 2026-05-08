# 提交说明

## 提交内容

1. 场景案例 PDF 文档：`docs/redis-scenes-case.pdf`
2. 讲解演示视频：`docs/redis-scenes-demo.mp4`
3. Redis 学习小结：见本文“Redis 部分内容学习小结”

## 本次实现内容

本项目在原有短信验证码案例基础上，新增 `scene` 包，实现 Redis 点赞、统计、排行三个场景。

- 点赞：使用 Redis Set 记录每个帖子已点赞用户，解决重复点赞问题。
- 统计：使用 String 计数 PV，使用 Set 统计 UV。
- 排行：使用 ZSet 维护帖子热度分，按浏览和点赞动态更新排行榜。

## 接口演示顺序

1. 启动 Redis。
2. 启动 Spring Boot 项目。
3. 调用 `POST /api/redis-scenes/demo-data` 初始化演示数据。
4. 调用 `POST /api/redis-scenes/posts/1004/views` 记录浏览。
5. 调用 `POST /api/redis-scenes/posts/1004/likes/user-9` 点赞。
6. 调用 `GET /api/redis-scenes/posts/1004/statistics` 查看统计结果。
7. 调用 `GET /api/redis-scenes/posts/rank?size=5` 查看排行榜。

## Redis 部分内容学习小结

通过本次练习，我对 Redis 的认识从“缓存字符串”扩展到了“用合适的数据结构解决具体业务问题”。

短信验证码适合用 String 加过期时间，因为验证码只需要按手机号保存一个短期值。点赞场景更适合 Set，因为 Set 可以天然去重，能避免同一个用户重复点赞导致计数错误。访问量 PV 可以用 String 的自增操作实现，`INCR` 是原子操作，写法简单，适合高频计数。UV 不能简单累加，否则同一个用户重复访问会被多次统计，所以使用 Set 保存访问过的用户 id，再通过集合大小得到独立访客数。

排行榜场景让我理解了 ZSet 的价值。ZSet 同时保存 member 和 score，可以在写入业务行为时更新分数，在查询时直接按分数倒序取 Top N。和数据库每次排序相比，Redis ZSet 更适合实时热榜这类读写频繁、只关心前几名的场景。

另外，本次实现也体会到 Redis key 设计的重要性。统一前缀 `week07:scene:` 可以让业务数据边界更清楚，也方便演示时批量清理。真实项目中还需要继续考虑缓存过期、数据落库、异常回滚、热点 key、并发一致性等问题。
