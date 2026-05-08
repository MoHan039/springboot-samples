package top.jxma.springbootweek07.scene.dto;

import jakarta.validation.constraints.NotBlank;

public record ViewEventRequest(
        @NotBlank(message = "用户 id 不能为空")
        String userId
) {
}
