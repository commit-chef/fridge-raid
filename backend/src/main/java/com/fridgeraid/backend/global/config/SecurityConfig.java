package com.fridgeraid.backend.global.config;

import com.fridgeraid.backend.global.security.DevUserAuthenticationFilter;
import com.fridgeraid.backend.global.security.SecurityAccessDeniedHandler;
import com.fridgeraid.backend.global.security.SecurityAuthenticationEntryPoint;
import java.util.List;
import java.util.UUID;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 파일명 : SecurityConfig.java
 * 설명   : Spring Security 설정 (인증 필요 경로, CSRF, CORS, 401/403 응답)
 *          - CORS: 프론트 주소(app.cors.allowed-origins)에서 오는 요청을 허용한다.
 *          - 401/403: 필터에서 막힌 요청도 GlobalExceptionHandler와 같은 에러 형식으로 응답한다.
 *          - 토큰을 Authorization 헤더로 보내므로 쿠키는 쓰지 않는다. (allowCredentials false)
 *          - 인증: Supabase JWT를 공개키(JWKS)로 검증한다. 세션은 만들지 않는다. (2026-12-14 전혜린)
 * 작성자 : 김승주
 * 작성일 : 2026-12-01
 */
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	@Value("${app.dev-user.enabled:false}")
	private boolean devUserEnabled;

	@Value("${app.dev-user.id:}")
	private String devUserId;

	private static final String[] PUBLIC_PATHS = {
		"/actuator/health", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/api/codes"
	};

	private final SecurityAuthenticationEntryPoint authenticationEntryPoint; // 추가
	private final SecurityAccessDeniedHandler accessDeniedHandler; // 추가

	@Value("${app.cors.allowed-origins}")
	private List<String> allowedOrigins;

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
			.cors(Customizer.withDefaults())
			.exceptionHandling(ex -> ex // 추가
				.authenticationEntryPoint(authenticationEntryPoint)
				.accessDeniedHandler(accessDeniedHandler))
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(PUBLIC_PATHS).permitAll()
				.anyRequest().authenticated())
			// Supabase access token(Authorization: Bearer ...) 검증. 잘못된 토큰도 같은 401 형식으로 응답한다
			.oauth2ResourceServer(oauth2 -> oauth2
				.jwt(Customizer.withDefaults())
				.authenticationEntryPoint(authenticationEntryPoint));
		if (devUserEnabled) { // 추가: local 개발용 임시 사용자
			http.addFilterBefore(new DevUserAuthenticationFilter(UUID.fromString(devUserId)),
				AuthorizationFilter.class);
		}
		return http.build();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowedOrigins(allowedOrigins);
		config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Trace-Id"));
		config.setExposedHeaders(List.of("X-Trace-Id"));
		config.setAllowCredentials(false);
		config.setMaxAge(3600L);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);
		return source;
	}
}
