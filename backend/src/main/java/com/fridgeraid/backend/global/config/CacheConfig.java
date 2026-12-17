package com.fridgeraid.backend.global.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * 파일명 : CacheConfig.java
 * 설명   : @Cacheable 캐시를 켜는 설정. 저장소는 Redis (application.yaml의 spring.cache)
 *          - 키 모양: {캐시이름}::{키}  예) codes::UNIT
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Configuration
@EnableCaching
public class CacheConfig {}
