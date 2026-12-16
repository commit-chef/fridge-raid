package com.fridgeraid.backend.domain.code.repository;

import com.fridgeraid.backend.domain.code.entity.Code;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 파일명 : CodeRepository.java
 * 설명   : 공통 코드 조회
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
public interface CodeRepository extends JpaRepository<Code, Long> {

	/** 그룹의 사용 중인 코드를 정렬 순서대로 */
	@Query("""
		SELECT c FROM Code c
		WHERE c.groupCode = :groupCode
		  AND c.active = true
		ORDER BY c.sortOrder
		""")
	List<Code> findActiveByGroupCode(@Param("groupCode")
	String groupCode);
}
