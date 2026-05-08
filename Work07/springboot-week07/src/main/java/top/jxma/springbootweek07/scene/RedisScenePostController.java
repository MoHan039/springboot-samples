package top.jxma.springbootweek07.scene;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import top.jxma.springbootweek07.scene.dto.LikeView;
import top.jxma.springbootweek07.scene.dto.RankItemView;
import top.jxma.springbootweek07.scene.dto.SeedDemoView;
import top.jxma.springbootweek07.scene.dto.StatisticView;
import top.jxma.springbootweek07.scene.dto.ViewEventRequest;
import top.jxma.springbootweek07.sms.dto.ApiResult;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Redis 场景案例 HTTP 接口。
 */
@RestController
@RequestMapping("/api/redis-scenes")
@RequiredArgsConstructor
public class RedisScenePostController {

    private final RedisScenePostService redisScenePostService;

    @PostMapping("/demo-data")
    public ApiResult<SeedDemoView> seedDemoData() {
        return ApiResult.success(redisScenePostService.seedDemoData());
    }

    @DeleteMapping("/demo-data")
    public ApiResult<Long> resetDemoData() {
        return ApiResult.success(redisScenePostService.resetDemoData());
    }

    @PostMapping("/posts/{postId}/likes/{userId}")
    public ApiResult<LikeView> like(@PathVariable Long postId, @PathVariable String userId) {
        return ApiResult.success(redisScenePostService.like(postId, userId));
    }

    @DeleteMapping("/posts/{postId}/likes/{userId}")
    public ApiResult<LikeView> unlike(@PathVariable Long postId, @PathVariable String userId) {
        return ApiResult.success(redisScenePostService.unlike(postId, userId));
    }

    @GetMapping("/posts/{postId}/likes/{userId}")
    public ApiResult<LikeView> likeStatus(@PathVariable Long postId, @PathVariable String userId) {
        return ApiResult.success(redisScenePostService.likeStatus(postId, userId));
    }

    @PostMapping("/posts/{postId}/views")
    public ApiResult<StatisticView> recordView(
            @PathVariable Long postId,
            @RequestBody @Valid ViewEventRequest request) {
        return ApiResult.success(redisScenePostService.recordView(postId, request.userId()));
    }

    @GetMapping("/posts/{postId}/statistics")
    public ApiResult<StatisticView> statistic(@PathVariable Long postId) {
        return ApiResult.success(redisScenePostService.statistic(postId));
    }

    @GetMapping("/posts/rank")
    public ApiResult<List<RankItemView>> rankTop(@RequestParam(defaultValue = "10") int size) {
        return ApiResult.success(redisScenePostService.rankTop(size));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResult<Void> onValid(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ApiResult.error(400, msg.isEmpty() ? "参数不合法" : msg);
    }
}
