package com.fridgeraid.backend.domain.code.controller;

import com.fridgeraid.backend.domain.code.dto.CodeResponse;
import com.fridgeraid.backend.domain.code.service.CodeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : CodeController.java
 * 설명   : 공통 코드 API. 로그인 없이 호출 가능 (SecurityConfig PUBLIC_PATHS)
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Tag(name = "공통 코드")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/codes")
public class CodeController {

	private final CodeService codeService;

	@Operation(summary = "그룹별 공통 코드 조회", description = "group: UNIT(단위), INGREDIENT_CATEGORY(재료 분류)")
	@GetMapping
	public List<CodeResponse> getCodes(@RequestParam @NotBlank
	String group) {
		return codeService.getCodes(group);
	}
}
