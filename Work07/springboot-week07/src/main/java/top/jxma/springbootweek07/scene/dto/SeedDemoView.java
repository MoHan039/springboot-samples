package top.jxma.springbootweek07.scene.dto;

import java.util.List;

public record SeedDemoView(
        int postCount,
        List<RankItemView> rankTop
) {
}
