package com.fridgeraid.backend.domain.user.controller;

import com.fridgeraid.backend.domain.user.dto.MeResponse;
import com.fridgeraid.backend.domain.user.dto.RegisterMeResponse;
import com.fridgeraid.backend.domain.user.dto.SocialLoginInfo;
import com.fridgeraid.backend.domain.user.service.UserService;
import com.fridgeraid.backend.global.security.LoginUserId;
import io.swagger.v3.oas.annotations.Operation;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : UserController.java
 * 설명   : 내 정보 API (C-01)
 *          - POST /api/me: 로그인 직후 회원 등록. 처음이면 201, 이미 있으면 200
 *          - GET /api/me: 내 정보 조회
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@Operation(summary = "회원 등록 (로그인 직후 호출, 이미 있으면 그대로)")
	@PostMapping
	public ResponseEntity<RegisterMeResponse> register(@LoginUserId
	UUID userId, @AuthenticationPrincipal
	Jwt jwt) {
		RegisterMeResponse response = userService.register(SocialLoginInfo.of(userId, jwt));
		HttpStatus status = response.firstLogin() ? HttpStatus.CREATED : HttpStatus.OK;
		return ResponseEntity.status(status).body(response);
	}

	@Operation(summary = "내 정보 조회")
	@GetMapping
	public MeResponse getMe(@LoginUserId
	UUID userId) {
		return userService.getMe(userId);
	}
}
