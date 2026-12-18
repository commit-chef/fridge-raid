package com.fridgeraid.backend.infra.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fridgeraid.backend.global.error.BusinessException;
import jakarta.validation.Validation;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/**
 * 파일명 : LlmServiceTest.java
 * 설명   : AI 답을 DTO로 바꾸고, 틀리면 1번 재요청하는지 확인 (Gemini는 가짜로 대체)
 *          - LlmService 생성자(AiRateLimiter)·generate(userId) 변경에 맞게 수정 (2026-12-18 전혜린)
 * 작성자 : 승주
 * 작성일 : 2026-12-16
 */
class LlmServiceTest {

	record Sample(@NotBlank
	String menu) {
	}

	private static final UUID USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

	private final GeminiClient gemini = mock(GeminiClient.class);
	private final AiRateLimiter aiRateLimiter = mock(AiRateLimiter.class);
	private final LlmService service = new LlmService(
		gemini, JsonMapper.builder().build(), Validation.buildDefaultValidatorFactory().getValidator(), aiRateLimiter);

	@Test
	@DisplayName("정상 JSON이면 DTO로 돌려준다")
	void 정상() {
		when(gemini.generateJson(anyString())).thenReturn("{\"menu\":\"계란말이\"}");

		assertThat(service.generate(USER_ID, "p", Sample.class).menu()).isEqualTo("계란말이");
	}

	@Test
	@DisplayName("첫 답이 틀리면 한 번 더 요청해서 성공한다")
	void 재요청_성공() {
		when(gemini.generateJson(anyString())).thenReturn("이상한 답", "{\"menu\":\"김치볶음밥\"}");

		assertThat(service.generate(USER_ID, "p", Sample.class).menu()).isEqualTo("김치볶음밥");
		verify(gemini, times(2)).generateJson(anyString());
	}

	@Test
	@DisplayName("두 번 다 틀리면 AI_ERROR")
	void 재요청_실패() {
		when(gemini.generateJson(anyString())).thenReturn("{\"menu\":\"\"}");

		assertThatThrownBy(() -> service.generate(USER_ID, "p", Sample.class)).isInstanceOf(BusinessException.class);
		verify(gemini, times(2)).generateJson(anyString());
	}
}
