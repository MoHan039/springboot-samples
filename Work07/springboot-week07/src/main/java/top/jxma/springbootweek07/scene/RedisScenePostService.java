package top.jxma.springbootweek07.scene;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import top.jxma.springbootweek07.scene.dto.LikeView;
import top.jxma.springbootweek07.scene.dto.RankItemView;
import top.jxma.springbootweek07.scene.dto.SeedDemoView;
import top.jxma.springbootweek07.scene.dto.StatisticView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Redis 点赞、统计、排行综合场景。
 *
 * <p>点赞：Set 保存已点赞用户，天然去重。
 * <p>统计：String 计数 PV，Set 统计 UV。
 * <p>排行：ZSet 保存帖子热度分，按 score 倒序展示。
 */
@Service
@RequiredArgsConstructor
public class RedisScenePostService {

    private static final double VIEW_SCORE = 1D;
    private static final double LIKE_SCORE = 10D;

    private final StringRedisTemplate stringRedisTemplate;

    public LikeView like(Long postId, String userId) {
        String key = SceneRedisKey.likeUsers(postId);
        Long added = stringRedisTemplate.opsForSet().add(key, userId);
        if (Objects.equals(added, 1L)) {
            stringRedisTemplate.opsForZSet().incrementScore(SceneRedisKey.postRank(), postId.toString(), LIKE_SCORE);
        }
        return new LikeView(postId, userId, true, sizeOfSet(key));
    }

    public LikeView unlike(Long postId, String userId) {
        String key = SceneRedisKey.likeUsers(postId);
        Long removed = stringRedisTemplate.opsForSet().remove(key, userId);
        if (removed != null && removed > 0) {
            stringRedisTemplate.opsForZSet().incrementScore(SceneRedisKey.postRank(), postId.toString(), -LIKE_SCORE);
        }
        return new LikeView(postId, userId, false, sizeOfSet(key));
    }

    public LikeView likeStatus(Long postId, String userId) {
        String key = SceneRedisKey.likeUsers(postId);
        Boolean liked = stringRedisTemplate.opsForSet().isMember(key, userId);
        return new LikeView(postId, userId, Boolean.TRUE.equals(liked), sizeOfSet(key));
    }

    public StatisticView recordView(Long postId, String userId) {
        stringRedisTemplate.opsForValue().increment(SceneRedisKey.postPv(postId));
        stringRedisTemplate.opsForSet().add(SceneRedisKey.postUvUsers(postId), userId);
        stringRedisTemplate.opsForZSet().incrementScore(SceneRedisKey.postRank(), postId.toString(), VIEW_SCORE);
        return statistic(postId);
    }

    public StatisticView statistic(Long postId) {
        return new StatisticView(
                postId,
                readLong(SceneRedisKey.postPv(postId)),
                sizeOfSet(SceneRedisKey.postUvUsers(postId)),
                sizeOfSet(SceneRedisKey.likeUsers(postId)),
                scoreOf(postId)
        );
    }

    public List<RankItemView> rankTop(int size) {
        int limit = Math.max(1, Math.min(size, 50));
        Set<ZSetOperations.TypedTuple<String>> tuples =
                stringRedisTemplate.opsForZSet().reverseRangeWithScores(SceneRedisKey.postRank(), 0, limit - 1);
        List<RankItemView> result = new ArrayList<>();
        if (tuples == null) {
            return result;
        }
        long rankNo = 1;
        for (ZSetOperations.TypedTuple<String> tuple : tuples) {
            String value = tuple.getValue();
            if (value == null) {
                continue;
            }
            result.add(new RankItemView(rankNo++, Long.parseLong(value), defaultScore(tuple.getScore())));
        }
        return result;
    }

    public SeedDemoView seedDemoData() {
        resetDemoData();

        for (int i = 1; i <= 8; i++) {
            recordView(1001L, "user-" + i);
        }
        like(1001L, "user-1");
        like(1001L, "user-2");
        like(1001L, "user-3");

        for (int i = 1; i <= 5; i++) {
            recordView(1002L, "user-" + i);
        }
        like(1002L, "user-1");

        for (int i = 1; i <= 12; i++) {
            recordView(1003L, "user-" + ((i % 4) + 1));
        }
        like(1003L, "user-2");
        like(1003L, "user-4");

        return new SeedDemoView(3, rankTop(10));
    }

    public long resetDemoData() {
        Set<String> keys = stringRedisTemplate.keys(SceneRedisKey.allKeysPattern());
        if (keys == null || keys.isEmpty()) {
            return 0;
        }
        Long deleted = stringRedisTemplate.delete(keys);
        return deleted == null ? 0 : deleted;
    }

    private long readLong(String key) {
        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null || value.isBlank()) {
            return 0;
        }
        return Long.parseLong(value);
    }

    private long sizeOfSet(String key) {
        Long size = stringRedisTemplate.opsForSet().size(key);
        return size == null ? 0 : size;
    }

    private double scoreOf(Long postId) {
        Double score = stringRedisTemplate.opsForZSet().score(SceneRedisKey.postRank(), postId.toString());
        return defaultScore(score);
    }

    private double defaultScore(Double score) {
        return score == null ? 0D : score;
    }
}
