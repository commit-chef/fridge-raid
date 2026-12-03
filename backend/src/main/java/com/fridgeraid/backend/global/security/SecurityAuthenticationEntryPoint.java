package com.fridgeraid.backend.global.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * 파일명 : SecurityAuthenticationEntryPoint.java
 * 설명   : 로그인이 필요한 요청을 인증 없이 보냈을 때(401) 호출된다.
 *          - Security 필터는 컨트롤러 전에 실행되어 GlobalExceptionHandler에 닿지 않는다.
 *          - 예외를 HandlerExceptionResolver로 넘겨 GlobalExceptionHandler가 같은 형식(UNAUTHORIZED)으로 응답하게 한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-03
 */
@Component
public class SecurityAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final HandlerExceptionResolver resolver;

	public SecurityAuthenticationEntryPoint(@Qualifier("handlerExceptionResolver")
	HandlerExceptionResolver resolver) {
		this.resolver = resolver;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
		AuthenticationException authException) {
		resolver.resolveException(request, response, null, authException);
	}
}
