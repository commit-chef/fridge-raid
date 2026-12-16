package com.fridgeraid.backend.global.config;

import com.fridgeraid.backend.infra.llm.GeminiProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * 파일명 : RestClientConfig.java
 * 설명   : 외부 API 호출용 RestClient 설정
 *          - 외부 서비스마다 RestClient를 하나씩 만들고, 주소·인증 헤더·타임아웃을 여기서 정한다.
 *          - 타임아웃을 두는 이유: 외부가 응답하지 않으면 서버 스레드가 무한정 묶이기 때문이다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Configuration
@EnableConfigurationProperties(GeminiProperties.class)
public class RestClientConfig {

    @Bean
    RestClient geminiRestClient(RestClient.Builder builder, GeminiProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.connectTimeout());
        factory.setReadTimeout(props.readTimeout());

        return builder
            .baseUrl(props.baseUrl())
            .defaultHeader("x-goog-api-key", props.apiKey())
            .requestFactory(factory)
            .build();
    }
}
