package com.fridgeraid.backend.domain.user.controller;

import com.fridgeraid.backend.domain.user.dto.RegisterPushTokenRequest;
import com.fridgeraid.backend.domain.user.service.PushTokenService;
import com.fridgeraid.backend.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : PushTokenController.java
 * 설명   : 푸시 토큰 등록 API (C-01)
 *          - POST /api/push-tokens: 앱이 FCM 토큰을 받으면 호출. 성공하면 204
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@RestController
@RequiredArgsConstructor
public class PushTokenController {

	private final PushTokenService pushTokenService;

	@Operation(summary = "푸시 토큰 등록 (같은 토큰이면 회원만 바꿈)")
	@PostMapping("/api/push-tokens")
	public ResponseEntity<Void> register(@LoginUserId
	UUID userId, @Valid @RequestBody
	RegisterPushTokenRequest request) {
		pushTokenService.register(userId, request);
		return ResponseEntity.noContent().build();
	}
}
