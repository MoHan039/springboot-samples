package top.jxma.springbootweek07.scene.dto;

public record RankItemView(
        long rankNo,
        Long postId,
        double score
) {
}
