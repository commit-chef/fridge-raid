package com.fridgeraid.backend.global.config;

import com.fridgeraid.backend.global.security.LoginUserIdArgumentResolver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 파일명 : WebConfig.java
 * 설명   : Spring MVC 설정
 *          - @LoginUserId 파라미터를 처리하는 리졸버를 등록한다.
 * 작성자 : 전혜린
 * 작성일 : 2026-12-14
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

	private final LoginUserIdArgumentResolver loginUserIdArgumentResolver;

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(loginUserIdArgumentResolver);
	}
}
