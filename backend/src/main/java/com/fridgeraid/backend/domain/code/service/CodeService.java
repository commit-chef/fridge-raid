package com.fridgeraid.backend.domain.code.service;

import com.fridgeraid.backend.domain.code.dto.CodeResponse;
import com.fridgeraid.backend.domain.code.repository.CodeGroupRepository;
import com.fridgeraid.backend.domain.code.repository.CodeRepository;
import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 파일명 : CodeService.java
 * 설명   : 공통 코드 조회
 *          - 거의 바뀌지 않는 값이라 Redis에 1시간 캐시한다. (키: codes::{group})
 *          - 없는 그룹이면 404 NOT_FOUND
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CodeService {

	public static final String CACHE_NAME = "codes";

	private final CodeRepository codeRepository;
	private final CodeGroupRepository codeGroupRepository;

	@Cacheable(cacheNames = CACHE_NAME, key = "#group")
	public List<CodeResponse> getCodes(String group) {
		if (!codeGroupRepository.existsById(group)) {
			throw new BusinessException(CommonErrorCode.NOT_FOUND);
		}
		return codeRepository.findActiveByGroupCode(group)
			.stream()
			.map(CodeResponse::from)
			.toList();
	}
}
