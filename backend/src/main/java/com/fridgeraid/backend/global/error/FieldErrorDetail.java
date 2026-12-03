package com.fridgeraid.backend.global.error;

import org.springframework.validation.FieldError;

/**
 * 파일명 : FieldErrorDetail.java
 * 설명   : 입력값 검증 실패 시 details에 담는 필드별 오류 정보
 *          - 프론트는 field로 어떤 입력칸인지 찾아 reason을 아래에 표시한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
public record FieldErrorDetail(String field, String reason) {

	/** Spring의 FieldError를 응답용 형식으로 변환한다. */
	public static FieldErrorDetail from(FieldError fieldError) {
		return new FieldErrorDetail(fieldError.getField(), fieldError.getDefaultMessage());
	}
}
