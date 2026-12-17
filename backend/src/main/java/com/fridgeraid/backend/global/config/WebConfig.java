package com.fridgeraid.backend.global.config;

import com.fridgeraid.backend.global.security.CurrentUserArgumentResolver;
import com.fridgeraid.backend.global.security.LoginUserIdArgumentResolver;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 파일명 : WebConfig.java
 * 설명   : Spring MVC 설정. @CurrentUser 리졸버 등록
 *          - @LoginUserId 리졸버도 같이 등록한다. (2026-12-17 전혜린, main 병합 시 합침)
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

	private final CurrentUserArgumentResolver currentUserArgumentResolver;
	private final LoginUserIdArgumentResolver loginUserIdArgumentResolver;

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(currentUserArgumentResolver);
		resolvers.add(loginUserIdArgumentResolver);
	}
}
