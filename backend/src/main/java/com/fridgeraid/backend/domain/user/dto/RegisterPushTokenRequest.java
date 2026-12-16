package com.fridgeraid.backend.domain.user.dto;

import com.fridgeraid.backend.domain.user.entity.Platform;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 파일명 : RegisterPushTokenRequest.java
 * 설명   : POST /api/push-tokens 요청
 *          요청 예) { "token": "fcm...", "platform": "IOS" }
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public record RegisterPushTokenRequest(
	@NotBlank @Size(max = 512)
	String token,
	@NotNull
	Platform platform) {
}
