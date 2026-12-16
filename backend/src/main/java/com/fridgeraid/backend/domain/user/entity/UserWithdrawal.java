package com.fridgeraid.backend.domain.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일명 : UserWithdrawal.java
 * 설명   : 탈퇴 기록 (user_withdrawals 테이블)
 *          - 여기 있는 회원 id의 토큰으로 요청하면 401 AUTH_WITHDRAWN_USER로 막는다.
 *          - 탈퇴 API(DELETE /api/me)에서 만든다. 30일 뒤 정리 배치가 지운다.
 *          - created_at, updated_at은 DB 기본값(now())으로 채운다. 공통 BaseTimeEntity는 승주 님이 만들면 상속으로 바꾼다
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Entity
@Table(name = "user_withdrawals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserWithdrawal {

	@Id
	private UUID userId;

	@Column(nullable = false)
	private LocalDateTime withdrawnAt;

	public static UserWithdrawal of(UUID userId) {
		UserWithdrawal withdrawal = new UserWithdrawal();
		withdrawal.userId = userId;
		withdrawal.withdrawnAt = LocalDateTime.now();
		return withdrawal;
	}
}
