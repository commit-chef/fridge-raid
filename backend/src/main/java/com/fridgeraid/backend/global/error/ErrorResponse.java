package com.fridgeraid.backend.global.error;

import org.slf4j.MDC;

/**
 * 파일명 : ErrorResponse.java
 * 설명   : 모든 에러 응답의 공통 형식
 *          - 성공 응답과 구분하기 위해 error 객체 하나로 감싼다.
 *          - traceId는 TraceIdFilter가 MDC에 넣은 값을 꺼내 쓴다. (필터 적용 전에는 null)
 *          응답 예)
 *            {
 *              "error": {
 *                "code": "VALIDATION_ERROR",
 *                "message": "입력값을 확인해 주세요.",
 *                "details": [{ "field": "name", "reason": "공백일 수 없습니다" }],
 *                "traceId": "a1b2c3d4e5f6a7b8"
 *              }
 *            }
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
public record ErrorResponse(Body error) {

	/** MDC에서 traceId를 꺼낼 때 쓰는 키 (TraceIdFilter와 공유) */
	public static final String TRACE_ID_KEY = "traceId";

	/**
	 * @param code    프론트에서 분기할 에러 코드
	 * @param message 사용자에게 보여줄 메시지
	 * @param details 추가 정보 (검증 실패 필드 목록 등, 없으면 null)
	 * @param traceId 로그 추적용 ID
	 */
	public record Body(String code, String message, Object details, String traceId) {
	}

	public static ErrorResponse of(ErrorCode errorCode) {
		return of(errorCode, null);
	}

	public static ErrorResponse of(ErrorCode errorCode, Object details) {
		return new ErrorResponse(
			new Body(errorCode.getCode(), errorCode.getMessage(), details, MDC.get(TRACE_ID_KEY)));
	}
}
