package com.fridgeraid.backend.global.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fridgeraid.backend.global.error.BusinessException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 파일명 : CurrentUserArgumentResolverTest.java
 * 설명   : 로그인 정보에서 사용자 id를 꺼내는지, 없으면 401인지 확인
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
class CurrentUserArgumentResolverTest {

    private final CurrentUserArgumentResolver resolver = new CurrentUserArgumentResolver();

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("로그인 정보의 이름을 UUID로 돌려준다")
    void 사용자_id() {
        UUID id = UUID.randomUUID();
        SecurityContextHolder.getContext()
            .setAuthentication(new UsernamePasswordAuthenticationToken(id.toString(), null, List.of()));

        assertThat(resolver.resolveArgument(null, null, null, null)).isEqualTo(id);
    }

    @Test
    @DisplayName("로그인 정보가 없으면 401")
    void 로그인_없음() {
        assertThatThrownBy(() -> resolver.resolveArgument(null, null, null, null))
            .isInstanceOf(BusinessException.class);
    }
}
