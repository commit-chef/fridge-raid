package com.fridgeraid.backend.domain.code.repository;

import com.fridgeraid.backend.domain.code.entity.CodeGroup;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 파일명 : CodeGroupRepository.java
 * 설명   : 공통 코드 그룹 조회 (그룹 존재 여부 확인용)
 * 작성자 : 승주
 * 작성일 : 2026-12-16
 */
public interface CodeGroupRepository extends JpaRepository<CodeGroup, String> {}
