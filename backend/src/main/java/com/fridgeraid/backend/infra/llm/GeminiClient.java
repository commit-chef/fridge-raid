package com.fridgeraid.backend.infra.llm;

import com.fridgeraid.backend.global.error.BusinessException;
import com.fridgeraid.backend.global.error.CommonErrorCode;
import java.net.SocketTimeoutException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * 파일명 : GeminiClient.java
 * 설명   : Gemini generateContent API 호출. 프롬프트를 보내고 답(JSON 문자열)을 돌려준다.
 *          - 응답을 JSON으로 받도록 responseMimeType을 application/json으로 요청한다.
 *          - 실패 변환: 시간 초과 → AI_TIMEOUT(504), 그 외 오류·빈 응답 → AI_ERROR(502)
 *          - 로그에 API 키를 남기지 않는다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Slf4j
@Component
public class GeminiClient {

    private final RestClient restClient;
    private final GeminiProperties props;

    public GeminiClient(@Qualifier("geminiRestClient") RestClient restClient, GeminiProperties props) {
        this.restClient = restClient;
        this.props = props;
    }

    public String generateJson(String prompt) {
        GenerateRequest request = new GenerateRequest(
            List.of(new Content(List.of(new Part(prompt)))),
            new GenerationConfig("application/json"));
        try {
            GenerateResponse response = restClient.post()
                .uri("/models/{model}:generateContent", props.model())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GenerateResponse.class);
            return extractText(response);
        } catch (ResourceAccessException e) {
            if (e.getCause() instanceof SocketTimeoutException) {
                log.warn("[AI_TIMEOUT] Gemini 응답 시간 초과");
                throw new BusinessException(CommonErrorCode.AI_TIMEOUT);
            }
            log.error("[AI_ERROR] Gemini 연결 실패: {}", e.getMessage());
            throw new BusinessException(CommonErrorCode.AI_ERROR);
        } catch (RestClientResponseException e) {
            log.error("[AI_ERROR] Gemini 오류 응답 status={}", e.getStatusCode().value());
            throw new BusinessException(CommonErrorCode.AI_ERROR);
        }
    }

    private String extractText(GenerateResponse response) {
        if (response == null || response.candidates() == null || response.candidates().isEmpty()) {
            throw new BusinessException(CommonErrorCode.AI_ERROR);
        }
        Content content = response.candidates().get(0).content();
        if (content == null || content.parts() == null || content.parts().isEmpty()) {
            throw new BusinessException(CommonErrorCode.AI_ERROR);
        }
        return content.parts().get(0).text();
    }

    // Gemini 요청·응답 모양 (필요한 필드만)
    record GenerateRequest(List<Content> contents, GenerationConfig generationConfig) {}
    record GenerationConfig(String responseMimeType) {}
    record Content(List<Part> parts) {}
    record Part(String text) {}
    record GenerateResponse(List<Candidate> candidates) {}
    record Candidate(Content content) {}
}
