package com.fridgeraid.backend.domain.user.entity;

import java.util.Arrays;
import java.util.Optional;

/**
 * 파일명 : Provider.java
 * 설명   : 소셜 로그인 제공자
 *          - Supabase JWT의 app_metadata.provider 값(kakao, google, apple)을 바꿔 쓴다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public enum Provider {
	KAKAO, GOOGLE, APPLE;

	/** Supabase 값(소문자)으로 찾는다. 지원하지 않는 값이면 빈 값 */
	public static Optional<Provider> fromSupabase(String value) {
		if (value == null) {
			return Optional.empty();
		}
		return Arrays.stream(values())
			.filter(provider -> provider.name().equalsIgnoreCase(value))
			.findFirst();
	}
}
