package com.fridgeraid.backend.global.error;

import org.springframework.http.HttpStatus;

/**
 * 파일명 : ErrorCode.java
 * 설명   : 모든 에러 코드 enum이 구현하는 공통 인터페이스
 *          - 공통 에러(CommonErrorCode)와 도메인별 에러(FridgeErrorCode, RecipeErrorCode 등)를
 *            모두 ErrorCode 하나로 다루기 위해 인터페이스로 만든다.
 *          - BusinessException과 GlobalExceptionHandler는 어떤 도메인의 에러인지 몰라도
 *            ErrorCode만 보고 상태 코드, 코드, 메시지를 꺼내 처리한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
public interface ErrorCode {

	HttpStatus getStatus();

	String getCode();

	String getMessage();
}
