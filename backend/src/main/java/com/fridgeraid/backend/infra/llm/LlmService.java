package com.fridgeraid.backend.infra.llm;

import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

/**
 * 파일명 : LlmService.java
 * 설명   : 기능 코드가 AI를 부를 때 쓰는 입구
 *          - 답(JSON)을 원하는 DTO로 바꾸고, DTO의 검증 어노테이션(@NotBlank 등)으로 확인한다.
 *          - 형식이 틀리면 1번만 다시 요청한다. 그래도 틀리면 AI_ERROR(502)
 *          사용 예) RecipeAiResult r = llmService.generate(prompt, RecipeAiResult.class);
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LlmService {

    private static final int MAX_ATTEMPTS = 2;

    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public <T> T generate(String prompt, Class<T> type) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String json = geminiClient.generateJson(prompt);
            try {
                T result = objectMapper.readValue(json, type);
                Set<ConstraintViolation<T>> violations = validator.validate(result);
                if (violations.isEmpty()) {
                    return result;
                }
                log.warn("[AI] 응답 검증 실패 {}회차: {}", attempt, violations.iterator().next().getMessage());
            } catch (RuntimeException e) {
                log.warn("[AI] 응답 JSON 변환 실패 {}회차: {}", attempt, e.getMessage());
            }
        }
        throw new BusinessException(CommonErrorCode.AI_ERROR);
    }
}
