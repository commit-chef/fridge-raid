package com.fridgeraid.backend.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * 파일명 : CommonErrorCode.java
 * 설명   : 도메인과 상관없이 모든 API에서 쓰는 공통 에러 코드
 *          - 도메인 전용 에러는 각 도메인에 XxxErrorCode enum을 따로 만든다.
 *          - code는 enum 이름을 그대로 쓴다. (예: NOT_FOUND → "NOT_FOUND")
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

	// 400 요청 오류
	VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "입력값을 확인해 주세요."),
	INVALID_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 요청이에요."),

	// 401, 403 인증·권한
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요해요."),
	FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없어요."),

	// 404, 405, 409 리소스·상태
	NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 정보를 찾을 수 없어요."),
	METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식이에요."),
	CONFLICT(HttpStatus.CONFLICT, "이미 처리된 요청이에요."),

	// 413, 429 제한
	FILE_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "파일 용량이 너무 커요."),
	RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많아요. 잠시 후 다시 시도해 주세요."),

	// 5xx 서버·외부 서비스
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "잠시 후 다시 시도해 주세요."),
	AI_ERROR(HttpStatus.BAD_GATEWAY, "AI 응답을 받지 못했어요. 잠시 후 다시 시도해 주세요."),
	SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "서비스를 잠시 이용할 수 없어요."),
	AI_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "AI 응답이 늦어지고 있어요. 잠시 후 다시 시도해 주세요.");

	private final HttpStatus status;
	private final String message;

	/** enum 이름을 그대로 에러 코드로 사용한다. */
	@Override
	public String getCode() {
		return name();
	}
}
