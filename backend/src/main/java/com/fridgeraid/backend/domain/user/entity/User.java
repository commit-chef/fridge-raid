package com.fridgeraid.backend.domain.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일명 : User.java
 * 설명   : 회원 (users 테이블)
 *          - id는 Supabase JWT의 sub와 같은 값이다.
 *          - 행은 UserRepository.insertIfAbsent로 만든다. (동시에 두 번 불러도 한 번만 생기게)
 *          - created_at, updated_at은 DB 기본값(now())으로 채운다. 공통 BaseTimeEntity는 승주 님이 만들면 상속으로 바꾼다
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

	@Id
	private UUID id;

	private String email;

	@Column(nullable = false, length = 30)
	private String nickname;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private Provider provider;
}
