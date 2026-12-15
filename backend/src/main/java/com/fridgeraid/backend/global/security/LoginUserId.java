package com.fridgeraid.backend.global.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 파일명 : LoginUserId.java
 * 설명   : 컨트롤러 파라미터에 붙이면 로그인한 회원의 id(UUID)를 넣어 준다.
 *          - 값은 Supabase JWT의 sub이고, users.id와 같다.
 *          사용 예)
 *            public MeResponse getMe(@LoginUserId UUID userId) { ... }
 * 작성자 : 전혜린
 * 작성일 : 2026-12-14
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoginUserId{}
