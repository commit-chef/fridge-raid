package com.fridgeraid.backend.global.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 파일명 : OpenApiConfig.java
 * 설명   : Swagger(API 문서) 설정
 *          - 문서 제목과 설명을 붙인다.
 *          - 오른쪽 위 Authorize 버튼에 토큰을 한 번 넣으면 모든 API 요청에 Authorization 헤더가 붙는다.
 *            (로그인이 붙은 뒤에도 Swagger에서 API를 시험하기 위해서)
 * 작성자 : 김승주
 * 작성일 : 2026-12-14
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("냉장고 털이 API")
                .description("냉장고 재료 관리와 레시피 추천 API")
                .version("v1"))
            .components(new Components()
                .addSecuritySchemes(BEARER, new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }
}
