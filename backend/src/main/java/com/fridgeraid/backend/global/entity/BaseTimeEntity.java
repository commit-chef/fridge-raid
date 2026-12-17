package com.fridgeraid.backend.global.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

/**
 * 파일명 : BaseTimeEntity.java
 * 설명   : 모든 엔티티가 상속하는 생성·수정 시각 공통 클래스
 *          - 저장할 때 created_at, 수정할 때 updated_at을 JPA가 자동으로 채운다. (JpaConfig의 @EnableJpaAuditing 필요)
 *          - 테이블을 만드는 Flyway SQL에는 created_at, updated_at 컬럼을 꼭 넣는다.
 *          사용 예) public class FridgeItem extends BaseTimeEntity { ... }
 * 작성자 : 김승주
 * 작성일 : 2026-12-14
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

	@CreatedDate
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@LastModifiedDate
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
