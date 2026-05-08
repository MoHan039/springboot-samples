package top.jxma.springbootweek07.scene.dto;

public record StatisticView(
        Long postId,
        long pv,
        long uv,
        long likeCount,
        double rankScore
) {
}
