package com.fridgeraid.backend.global.security;

import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.util.UUID;
import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 파일명 : LoginUserIdArgumentResolver.java
 * 설명   : @LoginUserId UUID 파라미터에 JWT의 sub를 UUID로 바꿔 넣는다.
 *          - 토큰 서명·만료·발급자 검증은 Security 필터가 먼저 끝낸 상태다.
 *          - 토큰이 없거나 sub가 UUID 형식이 아니면 401 UNAUTHORIZED로 응답한다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-14
 */
@Component
public class LoginUserIdArgumentResolver implements HandlerMethodArgumentResolver {

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.hasParameterAnnotation(LoginUserId.class)
			&& UUID.class.equals(parameter.getParameterType());
	}

	@Override
	public UUID resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
		NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !(authentication.getPrincipal() instanceof Jwt jwt)) {
			throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
		}
		try {
			return UUID.fromString(jwt.getSubject());
		} catch (IllegalArgumentException | NullPointerException e) {
			throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
		}
	}
}
