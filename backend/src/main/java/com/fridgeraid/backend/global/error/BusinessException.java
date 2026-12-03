package com.fridgeraid.backend.global.error;

import lombok.Getter;

/**
 * 파일명 : BusinessException.java
 * 설명   : 서비스 로직에서 우리가 직접 던지는 예외
 *          - RuntimeException을 상속해 throws 선언 없이 던질 수 있다.
 *          - ErrorCode만 넘기면 GlobalExceptionHandler가 상태 코드, 코드, 메시지로 응답을 만든다.
 *          - 도메인별 예외 클래스를 따로 만들지 않고 이 예외 하나에 도메인 ErrorCode를 넘겨 쓴다.
 *          사용 예)
 *            throw new BusinessException(CommonErrorCode.NOT_FOUND);
 *            throw new BusinessException(FridgeErrorCode.FRIDGE_NOT_FOUND, Map.of("fridgeId", id));
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
@Getter
public class BusinessException extends RuntimeException {

	/** 응답에 쓸 에러 코드 (상태 코드, 코드, 메시지) */
	private final ErrorCode errorCode;

	/** 응답 details에 넣을 추가 정보 (없으면 null) */
	private final transient Object details;

	public BusinessException(ErrorCode errorCode) {
		this(errorCode, null);
	}

	public BusinessException(ErrorCode errorCode, Object details) {
		super(errorCode.getMessage());
		this.errorCode = errorCode;
		this.details = details;
	}
}
