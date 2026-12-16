package com.fridgeraid.backend.domain.user.service;

import com.fridgeraid.backend.domain.user.dto.MeResponse;
import com.fridgeraid.backend.domain.user.dto.RegisterMeResponse;
import com.fridgeraid.backend.domain.user.dto.SocialLoginInfo;
import com.fridgeraid.backend.domain.user.entity.Provider;
import com.fridgeraid.backend.domain.user.entity.User;
import com.fridgeraid.backend.domain.user.error.UserErrorCode;
import com.fridgeraid.backend.domain.user.repository.UserRepository;
import com.fridgeraid.backend.domain.user.repository.UserWithdrawalRepository;
import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 파일명 : UserService.java
 * 설명   : 회원(C-01) 등록·조회
 *          - register: 로그인 직후 한 번. 없으면 만들고(201), 있으면 그대로(200)
 *          - getMe: 조회만. 없으면 404 USER_NOT_FOUND
 *          - 둘 다 탈퇴 기록이 있는 회원이면 401 AUTH_WITHDRAWN_USER
 *          - getUser: 다른 서비스에서 회원이 있는지 확인할 때 쓴다
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

	private static final int NICKNAME_MAX_LENGTH = 30;
	private static final String DEFAULT_NICKNAME_PREFIX = "요리사";

	private final UserRepository userRepository;
	private final UserWithdrawalRepository userWithdrawalRepository;

	@Transactional
	public RegisterMeResponse register(SocialLoginInfo loginInfo) {
		checkNotWithdrawn(loginInfo.userId());
		Provider provider = Provider.fromSupabase(loginInfo.provider())
			.orElseThrow(() -> new BusinessException(CommonErrorCode.INVALID_REQUEST));

		int inserted = userRepository.insertIfAbsent(loginInfo.userId(), loginInfo.email(),
			toNickname(loginInfo.name()), provider.name());
		boolean firstLogin = inserted == 1;
		if (firstLogin) {
			log.info("[USER_REGISTERED] userId={}", loginInfo.userId());
			// TODO 승주 서비스로 user_settings 기본값과 기본 양념을 같은 트랜잭션에서 만든다 (메서드 이름 합의 후 연결)
		}
		return RegisterMeResponse.of(getUser(loginInfo.userId()), firstLogin);
	}

	public MeResponse getMe(UUID userId) {
		checkNotWithdrawn(userId);
		return MeResponse.from(getUser(userId));
	}

	public User getUser(UUID userId) {
		return userRepository.findById(userId)
			.orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND));
	}

	private void checkNotWithdrawn(UUID userId) {
		if (userWithdrawalRepository.existsById(userId)) {
			throw new BusinessException(UserErrorCode.AUTH_WITHDRAWN_USER);
		}
	}

	/** 제공자 이름이 없으면 "요리사1234"처럼 만든다. 30자를 넘으면 자른다 */
	private String toNickname(String name) {
		if (name == null || name.isBlank()) {
			return DEFAULT_NICKNAME_PREFIX + ThreadLocalRandom.current().nextInt(1000, 10000);
		}
		String trimmed = name.strip();
		return trimmed.length() > NICKNAME_MAX_LENGTH ? trimmed.substring(0, NICKNAME_MAX_LENGTH) : trimmed;
	}
}
