package com.fridgeraid.backend.global.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 파일명 : CurrentUser.java
 * 설명   : 컨트롤러 파라미터에 붙이면 로그인한 사용자 id(UUID)를 넣어 준다.
 *          사용 예) public List<...> list(@CurrentUser UUID userId)
 *          - 실제 값은 CurrentUserArgumentResolver가 채운다.
 * 작성자 : 승주
 * 작성일 : 2026-12-16
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentUser {
}
