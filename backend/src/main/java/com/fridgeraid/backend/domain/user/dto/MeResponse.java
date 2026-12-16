package com.fridgeraid.backend.domain.user.dto;

import com.fridgeraid.backend.domain.user.entity.Provider;
import com.fridgeraid.backend.domain.user.entity.User;
import java.util.UUID;

/**
 * 파일명 : MeResponse.java
 * 설명   : GET /api/me 응답 (내 정보)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public record MeResponse(
	UUID id,
	String nickname,
	String email,
	Provider provider) {

	public static MeResponse from(User user) {
		return new MeResponse(user.getId(), user.getNickname(), user.getEmail(), user.getProvider());
	}
}
