package com.fridgeraid.backend.global.security;

import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.util.UUID;
import org.springframework.core.MethodParameter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * 파일명 : CurrentUserArgumentResolver.java
 * 설명   : @CurrentUser UUID 파라미터에 로그인한 사용자 id를 넣는다.
 *          - Spring Security의 Authentication.getName()을 UUID로 바꾼다.
 *            local: DevUserAuthenticationFilter가 넣은 임시 사용자 id
 *            로그인 연동 후: JWT의 sub(Supabase 사용자 id)
 *          - 로그인 정보가 없거나 UUID가 아니면 401 UNAUTHORIZED
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Component
public class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUser.class)
            && parameter.getParameterType().equals(UUID.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
        try {
            return UUID.fromString(auth.getName());
        } catch (IllegalArgumentException e) {
            throw new BusinessException(CommonErrorCode.UNAUTHORIZED);
        }
    }
}
