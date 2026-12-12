package com.yupi.codertestbackend.service;

import com.yupi.codertestbackend.exception.BusinessException;
import com.yupi.codertestbackend.model.vo.ErrorCode;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证 AI 限流：同一用户同一窗口前 10 次通过，第 11 次抛 42900。
 * 只测限流组件，不触发真实 AI 调用。
 */
@SpringBootTest
@ActiveProfiles("local")
class AiRateLimiterTest {

    @Resource
    private AiRateLimiter aiRateLimiter;

    @Test
    void rejectsAfterExceedingLimit() {
        long userId = 4242424242L;
        for (int i = 0; i < 10; i++) {
            aiRateLimiter.check(userId);
        }
        BusinessException ex = assertThrows(BusinessException.class,
                () -> aiRateLimiter.check(userId));
        assertEquals(ErrorCode.TOO_MANY_REQUESTS.getCode(), ex.getCode());
    }
}
