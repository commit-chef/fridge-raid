package com.fridgeraid.backend.infra.llm;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 파일명 : GeminiProperties.java
 * 설명   : application.yaml의 app.gemini 설정을 읽는 객체
 *          - api-key는 환경변수 GEMINI_API_KEY에서 읽는다. (코드·yaml·커밋에 키를 쓰지 않는다)
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@ConfigurationProperties(prefix = "app.gemini")
public record GeminiProperties(
    String baseUrl,
    String model,
    String apiKey,
    Duration connectTimeout,
    Duration readTimeout) {
}
