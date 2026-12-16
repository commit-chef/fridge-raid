package com.fridgeraid.backend.domain.code.dto;

import com.fridgeraid.backend.domain.code.entity.Code;
import java.io.Serializable;

/**
 * 파일명 : CodeResponse.java
 * 설명   : 공통 코드 응답. 예) { "code": "EA", "name": "개" }
 *          - Redis 캐시에 저장되므로 Serializable을 구현한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
public record CodeResponse(String code, String name) implements Serializable {

	public static CodeResponse from(Code code) {
		return new CodeResponse(code.getCode(), code.getName());
	}
}
