package com.fridgeraid.backend.global.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 파일명 : RequestLoggingFilter.java
 * 설명   : 요청마다 "메서드 경로 상태코드 처리시간"을 한 줄로 기록하는 필터
 *          예) [a1b2c3d4e5f6a7b8] GET /api/fridges 200 35ms
 *          - TraceIdFilter 바로 다음에 실행되어 traceId가 함께 찍힌다.
 *          - health 체크, Swagger 요청은 너무 많아서 기록하지 않는다.
 *          - 쿼리스트링과 바디는 기록하지 않는다. (토큰, 개인정보 노출 방지)
 *          - 5xx는 warn, 나머지는 info로 남긴다.
 * 작성자 : 승주
 * 작성일 : 2026-12-03
 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RequestLoggingFilter extends OncePerRequestFilter {

	private static final String[] SKIP_PREFIXES = {"/actuator", "/swagger-ui", "/v3/api-docs", "/favicon.ico"};

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String uri = request.getRequestURI();
		for (String prefix : SKIP_PREFIXES) {
			if (uri.startsWith(prefix)) {
				return true;
			}
		}
		return false;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
		throws ServletException, IOException {
		long start = System.currentTimeMillis();
		try {
			chain.doFilter(request, response);
		} finally {
			long elapsed = System.currentTimeMillis() - start;
			int status = response.getStatus();
			if (status >= 500) {
				log.warn("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), status, elapsed);
			} else {
				log.info("{} {} {} {}ms", request.getMethod(), request.getRequestURI(), status, elapsed);
			}
		}
	}
}
