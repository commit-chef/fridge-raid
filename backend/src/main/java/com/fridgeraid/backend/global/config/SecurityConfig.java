package com.fridgeraid.backend.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 파일명 : SecurityConfig.java
 * 설명   : 보안 설정. health, Swagger만 열고 나머지는 로그인 필요
 * 작성자 : 김승주
 * 작성일 : 2026-12-01
 */
@Configuration
public class SecurityConfig {

	/** 로그인 없이 접근할 수 있는 주소 */
	private static final String[] PUBLIC_PATHS = {
		"/actuator/health",
		"/swagger-ui.html",
		"/swagger-ui/**",
		"/v3/api-docs/**"
	};

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// JWT를 헤더로 보내는 API라 쿠키 기반 공격을 막는 CSRF는 끈다
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(PUBLIC_PATHS).permitAll()
				.anyRequest().authenticated());
		return http.build();
	}
}
