package com.fridgeraid.backend.domain.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.fridgeraid.backend.TestcontainersConfiguration;
import com.fridgeraid.backend.domain.code.dto.CodeResponse;
import com.fridgeraid.backend.domain.code.service.CodeService;
import com.fridgeraid.backend.global.error.BusinessException;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;

/**
 * 파일명 : CodeServiceTest.java
 * 설명   : 공통 코드 조회, 없는 그룹 404, Redis 캐시 저장 확인
 * 작성자 : 승주
 * 작성일 : 2026-12-16
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CodeServiceTest {

	@Autowired
	private CodeService codeService;

	@Autowired
	private CacheManager cacheManager;

	@Test
	@DisplayName("UNIT 그룹은 정렬 순서대로 8개를 돌려준다")
	void 단위_조회() {
		List<CodeResponse> codes = codeService.getCodes("UNIT");

		assertThat(codes).hasSize(8);
		assertThat(codes.get(0)).isEqualTo(new CodeResponse("EA", "개"));
	}

	@Test
	@DisplayName("없는 그룹이면 BusinessException(NOT_FOUND)")
	void 없는_그룹() {
		assertThatThrownBy(() -> codeService.getCodes("NOPE"))
			.isInstanceOf(BusinessException.class);
	}

	@Test
	@DisplayName("한 번 조회하면 Redis 캐시에 저장된다")
	void 캐시_저장() {
		codeService.getCodes("INGREDIENT_CATEGORY");

		// Redis 저장이 호출 직후 바로 반영되지 않을 수 있어서 최대 2초 기다린다
		await().atMost(Duration.ofSeconds(2))
			.untilAsserted(() -> assertThat(
				cacheManager.getCache(CodeService.CACHE_NAME).get("INGREDIENT_CATEGORY")).isNotNull());
	}
}
