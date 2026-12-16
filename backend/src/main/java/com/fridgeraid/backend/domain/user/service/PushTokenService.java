package com.fridgeraid.backend.domain.user.service;

import com.fridgeraid.backend.domain.user.dto.RegisterPushTokenRequest;
import com.fridgeraid.backend.domain.user.repository.PushTokenRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 파일명 : PushTokenService.java
 * 설명   : 푸시 토큰(FCM) 등록
 *          - 회원 등록(POST /api/me) 전이면 404 USER_NOT_FOUND
 *          - 같은 토큰이 이미 있으면 회원과 기기 종류만 바꾼다 (다른 계정으로 로그인한 같은 기기)
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PushTokenService {

	private final UserService userService;
	private final PushTokenRepository pushTokenRepository;

	@Transactional
	public void register(UUID userId, RegisterPushTokenRequest request) {
		userService.getUser(userId);
		pushTokenRepository.upsert(userId, request.token(), request.platform().name());
	}
}
