package com.fridgeraid.backend.infra.llm;

import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.time.Duration;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 파일명 : AiRateLimiter.java
 * 설명   : 사용자별 AI 호출 횟수 제한 (Redis)
 *          - 키: ratelimit:ai:{userId}, 값: 이번 구간의 호출 횟수
 *          - 구간 첫 호출에 만료 시간(window)을 걸어, 시간이 지나면 키가 사라지고 횟수가 0부터 다시 시작한다.
 *          - 넘으면 429 RATE_LIMITED. AI 비용 폭주와 버튼 연타를 막는다.
 *          - INCR와 EXPIRE가 한 번에 실행되지 않아, 아주 드물게 만료가 안 걸릴 수 있다.
 *            그래서 횟수가 1이 아니어도 만료 시간이 없으면 다시 건다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Slf4j
@Component
public class AiRateLimiter {

    private static final String KEY_PREFIX = "ratelimit:ai:";

    private final StringRedisTemplate redisTemplate;
    private final int maxRequests;
    private final Duration window;

    public AiRateLimiter(StringRedisTemplate redisTemplate,
                         @Value("${app.ai.rate-limit.max-requests}") int maxRequests,
                         @Value("${app.ai.rate-limit.window}") Duration window) {
        this.redisTemplate = redisTemplate;
        this.maxRequests = maxRequests;
        this.window = window;
    }

    /** 호출 한 번을 세고, 제한을 넘으면 예외 */
    public void check(UUID userId) {
        String key = KEY_PREFIX + userId;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && (count == 1 || redisTemplate.getExpire(key) < 0)) {
            redisTemplate.expire(key, window);
        }
        if (count != null && count > maxRequests) {
            log.info("[RATE_LIMITED] userId={} count={}", userId, count);
            throw new BusinessException(CommonErrorCode.RATE_LIMITED);
        }
    }
}
