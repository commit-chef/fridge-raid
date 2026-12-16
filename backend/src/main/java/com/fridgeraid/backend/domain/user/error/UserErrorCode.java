package com.fridgeraid.backend.domain.user.error;

import com.fridgeraid.backend.global.error.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 파일명 : UserErrorCode.java
 * 설명   : 회원(C-01) 에러 코드
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Getter
@RequiredArgsConstructor
public enum UserErrorCode implements ErrorCode {

	AUTH_WITHDRAWN_USER(HttpStatus.UNAUTHORIZED, "탈퇴한 계정이에요."),
	USER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원 정보를 찾을 수 없어요.");

	private final HttpStatus status;
	private final String message;

	/** enum 이름을 그대로 에러 코드로 사용한다. */
	@Override
	public String getCode() {
		return name();
	}
}
