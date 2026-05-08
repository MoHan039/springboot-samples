package top.jxma.springbootweek07.sms;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import top.jxma.springbootweek07.sms.dto.SendCodeResponse;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * 短信验证码：使用 Redis String 存验证码，并设置过期时间，校验成功即删 key。
 */
@Service
@RequiredArgsConstructor
public class SmsVerifyCodeService {

    /** 验证码有效时间（秒） */
    public static final int DEFAULT_TTL_SECONDS = 5 * 60;

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 生成验证码并写入 Redis。生产环境应在调用短信平台发送后或发送成功后再落库/写缓存，此处为模拟发短信
     */
    public SendCodeResponse sendCode(String phone) {
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        String key = SmsRedisKey.ofPhone(phone);
        stringRedisTemplate.opsForValue().set(key, code, DEFAULT_TTL_SECONDS, TimeUnit.SECONDS);
        return new SendCodeResponse(phone, DEFAULT_TTL_SECONDS, code);
    }

    /**
     * 验证码正确则返回 true 并删除 key；错误或未过期/不存在则返回 false
     */
    public boolean validateCode(String phone, String input) {
        String key = SmsRedisKey.ofPhone(phone);
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached == null || !cached.equals(input)) {
            return false;
        }
        stringRedisTemplate.delete(key);
        return true;
    }
}
