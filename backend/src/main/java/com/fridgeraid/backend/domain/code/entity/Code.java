package com.fridgeraid.backend.domain.code.entity;

import com.fridgeraid.backend.global.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일명 : Code.java
 * 설명   : 공통 코드 (예: UNIT 그룹의 EA 개, G g)
 *          - active가 false면 목록에서 숨긴다. (지우지 않고 숨겨서 예전 데이터가 깨지지 않게)
 * 작성자 : 김승주
 * 작성일 : 2026-12-16
 */
@Getter
@Entity
@Table(name = "codes")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Code extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "group_code", nullable = false, length = 50)
	private String groupCode;

	@Column(nullable = false, length = 50)
	private String code;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(name = "sort_order", nullable = false)
	private int sortOrder;

	@Column(name = "is_active", nullable = false)
	private boolean active;
}
