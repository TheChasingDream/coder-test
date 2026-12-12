package com.yupi.codertestbackend.service;

import com.yupi.codertestbackend.exception.BusinessException;
import com.yupi.codertestbackend.model.vo.ErrorCode;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * AI 接口限流：按用户 + 固定时间窗计数，防止刷 LLM 额度
 */
@Component
public class AiRateLimiter {

    /** 每个窗口允许的最大 AI 调用次数 */
    private static final int MAX_PER_WINDOW = 10;
    /** 窗口大小（分钟） */
    private static final long WINDOW_MINUTES = 1;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 校验用户当前窗口内的 AI 调用配额，超出则抛 42900
     */
    public void check(Long userId) {
        long window = System.currentTimeMillis() / (WINDOW_MINUTES * 60_000);
        String key = "rate:ai:" + userId + ":" + window;

        Long count = stringRedisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            // 首次计数时设置过期，避免 key 永久驻留
            stringRedisTemplate.expire(key, Duration.ofMinutes(WINDOW_MINUTES * 2));
        }
        if (count != null && count > MAX_PER_WINDOW) {
            throw new BusinessException(ErrorCode.TOO_MANY_REQUESTS.getCode(),
                    ErrorCode.TOO_MANY_REQUESTS.getMessage());
        }
    }
}
