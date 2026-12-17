package com.fridgeraid.backend.infra.llm;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fridgeraid.backend.TestcontainersConfiguration;
import com.fridgeraid.backend.global.error.BusinessException;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * 파일명 : AiRateLimiterTest.java
 * 설명   : 제한 횟수까지는 통과하고, 넘으면 RATE_LIMITED인지 확인 (Redis 실제 사용)
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@SpringBootTest(properties = "app.ai.rate-limit.max-requests=3")
@Import(TestcontainersConfiguration.class)
class AiRateLimiterTest {

    @Autowired
    private AiRateLimiter rateLimiter;

    @Test
    @DisplayName("3번까지는 통과하고 4번째는 RATE_LIMITED")
    void 제한() {
        UUID userId = UUID.randomUUID();

        for (int i = 0; i < 3; i++) {
            assertThatCode(() -> rateLimiter.check(userId)).doesNotThrowAnyException();
        }
        assertThatThrownBy(() -> rateLimiter.check(userId)).isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("사용자마다 따로 센다")
    void 사용자별() {
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        for (int i = 0; i < 3; i++) {
            rateLimiter.check(a);
        }

        assertThatCode(() -> rateLimiter.check(b)).doesNotThrowAnyException();
    }
}
