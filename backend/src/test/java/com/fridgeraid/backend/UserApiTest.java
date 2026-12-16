package com.fridgeraid.backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * 파일명 : UserApiTest.java
 * 설명   : 내 정보 API(POST·GET /api/me)와 푸시 토큰 API(POST /api/push-tokens)를 검증
 *          - 실제 Postgres(Testcontainers)에 저장해서 확인한다.
 *          - 테스트마다 새 회원 id(UUID)를 써서 서로 영향을 주지 않는다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class UserApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	/** Supabase 카카오 로그인 토큰과 같은 모양의 테스트 토큰 */
	private RequestPostProcessor kakaoToken(UUID userId, String name) {
		return jwt().jwt(token -> token.subject(userId.toString())
			.claim("email", "test@example.com")
			.claim("app_metadata", Map.of("provider", "kakao"))
			.claim("user_metadata", name == null ? Map.of() : Map.of("name", name)));
	}

	@Test
	@DisplayName("처음 POST /api/me를 부르면 201과 firstLogin true, 두 번째는 200과 false")
	void 회원_등록() throws Exception {
		UUID userId = UUID.randomUUID();

		mockMvc.perform(post("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(userId.toString()))
			.andExpect(jsonPath("$.nickname").value("혜린"))
			.andExpect(jsonPath("$.email").value("test@example.com"))
			.andExpect(jsonPath("$.provider").value("KAKAO"))
			.andExpect(jsonPath("$.firstLogin").value(true));

		mockMvc.perform(post("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.firstLogin").value(false));

		Integer count = jdbcTemplate.queryForObject("SELECT count(*) FROM users WHERE id = ?", Integer.class,
			userId);
		assertThat(count).isEqualTo(1);
	}

	@Test
	@DisplayName("이름이 없으면 닉네임을 요리사+숫자 4자리로 만든다")
	void 기본_닉네임() throws Exception {
		mockMvc.perform(post("/api/me").with(kakaoToken(UUID.randomUUID(), null)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.nickname").value(org.hamcrest.Matchers.matchesPattern("요리사\\d{4}")));
	}

	@Test
	@DisplayName("GET /api/me는 등록 전이면 404 USER_NOT_FOUND, 등록 후에는 내 정보")
	void 내_정보_조회() throws Exception {
		UUID userId = UUID.randomUUID();

		mockMvc.perform(get("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.error.code").value("USER_NOT_FOUND"));

		mockMvc.perform(post("/api/me").with(kakaoToken(userId, "혜린")));

		mockMvc.perform(get("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(userId.toString()))
			.andExpect(jsonPath("$.firstLogin").doesNotExist());
	}

	@Test
	@DisplayName("탈퇴 기록이 있는 회원은 401 AUTH_WITHDRAWN_USER")
	void 탈퇴한_회원() throws Exception {
		UUID userId = UUID.randomUUID();
		jdbcTemplate.update("INSERT INTO user_withdrawals (user_id, withdrawn_at) VALUES (?, now())", userId);

		mockMvc.perform(post("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("AUTH_WITHDRAWN_USER"));

		mockMvc.perform(get("/api/me").with(kakaoToken(userId, "혜린")))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("AUTH_WITHDRAWN_USER"));
	}

	@Test
	@DisplayName("푸시 토큰을 등록하면 204, 같은 토큰을 다른 회원이 등록하면 회원이 바뀐다")
	void 푸시_토큰_등록() throws Exception {
		UUID first = UUID.randomUUID();
		UUID second = UUID.randomUUID();
		String token = "fcm-" + UUID.randomUUID();
		String body = "{\"token\": \"" + token + "\", \"platform\": \"ANDROID\"}";
		mockMvc.perform(post("/api/me").with(kakaoToken(first, "첫째")));
		mockMvc.perform(post("/api/me").with(kakaoToken(second, "둘째")));

		mockMvc.perform(post("/api/push-tokens").with(kakaoToken(first, "첫째"))
			.contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isNoContent());
		mockMvc.perform(post("/api/push-tokens").with(kakaoToken(second, "둘째"))
			.contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isNoContent());

		UUID owner = jdbcTemplate.queryForObject("SELECT user_id FROM push_tokens WHERE token = ?", UUID.class,
			token);
		assertThat(owner).isEqualTo(second);
	}

	@Test
	@DisplayName("푸시 토큰: 회원 등록 전이면 404, token이 비어 있으면 400")
	void 푸시_토큰_오류() throws Exception {
		UUID userId = UUID.randomUUID();

		mockMvc.perform(post("/api/push-tokens").with(kakaoToken(userId, "혜린"))
			.contentType(MediaType.APPLICATION_JSON).content("{\"token\": \"abc\", \"platform\": \"IOS\"}"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.error.code").value("USER_NOT_FOUND"));

		mockMvc.perform(post("/api/push-tokens").with(kakaoToken(userId, "혜린"))
			.contentType(MediaType.APPLICATION_JSON).content("{\"token\": \"\", \"platform\": \"IOS\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
	}
}
