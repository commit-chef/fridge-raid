package com.fridgeraid.backend.global.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 파일명 : DevUserAuthenticationFilter.java
 * 설명   : 로그인 기능이 붙기 전 local 개발용. 토큰 없는 요청을 임시 사용자로 로그인 처리한다.
 *          - app.dev-user.enabled=true인 프로필(local, h2)에서만 SecurityConfig가 등록한다. prod에는 절대 켜지 않는다.
 *          - Authorization 헤더가 있으면 건드리지 않는다. (실제 토큰 검증이 붙은 뒤에도 같이 쓸 수 있게)
 *          - @Component를 붙이지 않는다. 붙이면 Spring Boot가 서블릿 필터로 한 번 더 등록한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
public class DevUserAuthenticationFilter extends OncePerRequestFilter {

    private final UUID devUserId;

    public DevUserAuthenticationFilter(UUID devUserId) {
        this.devUserId = devUserId;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {
        if (request.getHeader(HttpHeaders.AUTHORIZATION) == null
            && SecurityContextHolder.getContext().getAuthentication() == null) {
            var auth = new UsernamePasswordAuthenticationToken(devUserId.toString(), null, List.of());
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
}
