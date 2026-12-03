package com.fridgeraid.backend.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * 파일명 : SecurityAccessDeniedHandler.java
 * 설명   : 로그인은 했지만 권한이 없는 요청일 때(403) 호출된다.
 *          - 예외를 HandlerExceptionResolver로 넘겨 GlobalExceptionHandler가 같은 형식(FORBIDDEN)으로 응답하게 한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-03
 */
@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {

	private final HandlerExceptionResolver resolver;

	public SecurityAccessDeniedHandler(@Qualifier("handlerExceptionResolver")
	HandlerExceptionResolver resolver) {
		this.resolver = resolver;
	}

	@Override
	public void handle(HttpServletRequest request, HttpServletResponse response,
		AccessDeniedException accessDeniedException) {
		resolver.resolveException(request, response, null, accessDeniedException);
	}
}
