package com.fridgeraid.backend.domain.user.dto;

import java.util.Map;
import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * 파일명 : SocialLoginInfo.java
 * 설명   : 회원 등록에 쓰는 로그인 정보 (Supabase JWT에서 꺼낸 값)
 *          - email: 없으면 null (카카오 이메일 미동의, 애플 이메일 가리기)
 *          - provider: app_metadata.provider (kakao, google, apple)
 *          - name: user_metadata.name, 없으면 user_metadata.full_name, 둘 다 없으면 null
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public record SocialLoginInfo(
	UUID userId,
	String email,
	String provider,
	String name) {

	public static SocialLoginInfo of(UUID userId, Jwt jwt) {
		Map<String, Object> appMetadata = jwt.getClaimAsMap("app_metadata");
		Map<String, Object> userMetadata = jwt.getClaimAsMap("user_metadata");
		return new SocialLoginInfo(
			userId,
			jwt.getClaimAsString("email"),
			stringValue(appMetadata, "provider"),
			firstNonBlank(stringValue(userMetadata, "name"), stringValue(userMetadata, "full_name")));
	}

	private static String stringValue(Map<String, Object> map, String key) {
		if (map == null || map.get(key) == null) {
			return null;
		}
		return map.get(key).toString();
	}

	private static String firstNonBlank(String first, String second) {
		if (first != null && !first.isBlank()) {
			return first;
		}
		if (second != null && !second.isBlank()) {
			return second;
		}
		return null;
	}
}
