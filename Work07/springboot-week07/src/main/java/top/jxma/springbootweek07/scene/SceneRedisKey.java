package top.jxma.springbootweek07.scene;

/**
 * Redis 场景案例的 key 规则。
 */
public final class SceneRedisKey {

    private static final String PREFIX = "week07:scene:";

    private SceneRedisKey() {
    }

    public static String likeUsers(Long postId) {
        return PREFIX + "post:" + postId + ":like-users";
    }

    public static String postPv(Long postId) {
        return PREFIX + "post:" + postId + ":pv";
    }

    public static String postUvUsers(Long postId) {
        return PREFIX + "post:" + postId + ":uv-users";
    }

    public static String postRank() {
        return PREFIX + "post:rank";
    }

    public static String allKeysPattern() {
        return PREFIX + "*";
    }
}
