package com.fridgeraid.backend;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fridgeraid.backend.global.security.LoginUserId;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 파일명 : JwtAuthenticationTest.java
 * 설명   : Supabase JWT 인증과 @LoginUserId 동작을 검증
 *          - 토큰 없음·잘못된 토큰은 401, 올바른 토큰이면 sub가 회원 id(UUID)로 들어오는지 확인한다.
 *          - TestcontainersConfiguration이 이 패키지 전용이라 루트 패키지에 둔다.
 *          - jwt()는 서명 검증을 건너뛰고 인증된 토큰을 넣어 주는 테스트 도구다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-14
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, JwtAuthenticationTest.TestController.class})
class JwtAuthenticationTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	@DisplayName("토큰 없이 요청하면 401 UNAUTHORIZED로 응답한다")
	void 토큰_없음() throws Exception {
		mockMvc.perform(get("/test/me"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
	}

	@Test
	@DisplayName("형식이 잘못된 토큰이면 401 UNAUTHORIZED로 응답한다")
	void 잘못된_토큰() throws Exception {
		mockMvc.perform(get("/test/me").header("Authorization", "Bearer not-a-jwt"))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
	}

	@Test
	@DisplayName("올바른 토큰이면 sub가 @LoginUserId로 들어온다")
	void 로그인_회원_id() throws Exception {
		UUID userId = UUID.randomUUID();

		mockMvc.perform(get("/test/me").with(jwt().jwt(token -> token.subject(userId.toString()))))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.userId").value(userId.toString()));
	}

	@Test
	@DisplayName("sub가 UUID 형식이 아니면 401 UNAUTHORIZED로 응답한다")
	void sub가_UUID가_아님() throws Exception {
		mockMvc.perform(get("/test/me").with(jwt().jwt(token -> token.subject("not-uuid"))))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
	}

	/** 테스트 전용 컨트롤러 */
	@RestController
	static class TestController {

		@GetMapping("/test/me")
		Map<String, UUID> me(@LoginUserId
		UUID userId) {
			return Map.of("userId", userId);
		}
	}
}
