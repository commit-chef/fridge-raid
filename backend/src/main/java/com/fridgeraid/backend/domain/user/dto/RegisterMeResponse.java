package com.fridgeraid.backend.domain.user.dto;

import com.fridgeraid.backend.domain.user.entity.Provider;
import com.fridgeraid.backend.domain.user.entity.User;
import java.util.UUID;

/**
 * 파일명 : RegisterMeResponse.java
 * 설명   : POST /api/me 응답
 *          - firstLogin: 이번에 처음 회원이 됐으면 true (앱은 S-02 알림 권한 안내로 간다)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public record RegisterMeResponse(
	UUID id,
	String nickname,
	String email,
	Provider provider,
	boolean firstLogin) {

	public static RegisterMeResponse of(User user, boolean firstLogin) {
		return new RegisterMeResponse(user.getId(), user.getNickname(), user.getEmail(), user.getProvider(),
			firstLogin);
	}
}
