package com.fridgeraid.backend.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 파일명 : JpaConfig.java
 * 설명   : JPA Auditing(생성·수정 시각 자동 입력)을 켜는 설정
 *          - 메인 클래스가 아니라 별도 설정 파일에 두는 이유:
 *            컨트롤러만 띄우는 테스트(@WebMvcTest)에서 JPA가 없어 에러가 나는 것을 막기 위해서다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-14
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
