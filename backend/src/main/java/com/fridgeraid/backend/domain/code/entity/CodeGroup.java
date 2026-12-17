package com.fridgeraid.backend.domain.code.entity;

import com.fridgeraid.backend.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일명 : CodeGroup.java
 * 설명   : 공통 코드 그룹 (예: UNIT 단위, INGREDIENT_CATEGORY 재료 분류)
 *          - 데이터는 Flyway SQL로만 넣고, 앱에서 수정하지 않는다.
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Getter
@Entity
@Table(name = "code_groups")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CodeGroup extends BaseTimeEntity {

	@Id
	@Column(name = "group_code", length = 50)
	private String groupCode;

	@Column(nullable = false, length = 100)
	private String name;

	private String description;
}
