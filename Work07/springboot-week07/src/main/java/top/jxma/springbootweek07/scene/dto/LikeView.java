package top.jxma.springbootweek07.scene.dto;

public record LikeView(
        Long postId,
        String userId,
        boolean liked,
        long likeCount
) {
}
