package com.fridgeraid.backend.global.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : GlobalExceptionHandlerTest.java
 * 설명   : GlobalExceptionHandler가 예외 종류별로 올바른 상태 코드와 에러 형식을 응답하는지 검증
 *          - 스프링 전체를 띄우지 않고 테스트용 컨트롤러 + 핸들러만 붙여 빠르게 확인한다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-02
 */
class GlobalExceptionHandlerTest {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
			.setControllerAdvice(new GlobalExceptionHandler())
			.build();
	}

	@Test
	@DisplayName("BusinessException은 ErrorCode의 상태 코드와 코드로 응답한다")
	void 비즈니스_예외() throws Exception {
		mockMvc.perform(get("/test/business")) // ① 요청: GET /test/business
			.andExpect(status().isNotFound()) // ② 확인: 상태 코드 404인가?
			.andExpect(jsonPath("$.error.code").value("NOT_FOUND")) // ③ 확인: error.code가 NOT_FOUND인가?
			.andExpect(jsonPath("$.error.message").value("요청한 정보를 찾을 수 없어요."));
	}

	@Test
	@DisplayName("입력값 검증 실패는 400과 필드별 오류 목록으로 응답한다")
	void 검증_실패() throws Exception {
		mockMvc.perform(post("/test/validation")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"name\": \"\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
			.andExpect(jsonPath("$.error.details[0].field").value("name"));
	}

	@Test
	@DisplayName("JSON 형식이 잘못되면 400 INVALID_REQUEST로 응답한다")
	void 잘못된_JSON() throws Exception {
		mockMvc.perform(post("/test/validation")
			.contentType(MediaType.APPLICATION_JSON)
			.content("{잘못된 json"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_REQUEST"));
	}

	@Test
	@DisplayName("지원하지 않는 HTTP 메서드는 405로 응답한다")
	void 지원하지_않는_메서드() throws Exception {
		mockMvc.perform(post("/test/business"))
			.andExpect(status().isMethodNotAllowed())
			.andExpect(jsonPath("$.error.code").value("METHOD_NOT_ALLOWED"));
	}

	@Test
	@DisplayName("예상하지 못한 예외는 500 INTERNAL_ERROR로 응답하고 내부 메시지를 노출하지 않는다")
	void 예상하지_못한_예외() throws Exception {
		mockMvc.perform(get("/test/unexpected"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"))
			.andExpect(jsonPath("$.error.message").value("잠시 후 다시 시도해 주세요."));
	}

	/** 테스트 전용 컨트롤러 */
	@RestController
	public static class TestController {

		@GetMapping("/test/business")
		public void business() {
			throw new BusinessException(CommonErrorCode.NOT_FOUND);
		}

		@PostMapping("/test/validation")
		public void validation(@Valid @RequestBody
		TestRequest request) {}

		@GetMapping("/test/unexpected")
		public void unexpected() {
			throw new IllegalStateException("내부 정보가 담긴 메시지");
		}
	}

	/** 테스트 전용 요청 DTO */
	public record TestRequest(@NotBlank
	String name) {
	}
}
