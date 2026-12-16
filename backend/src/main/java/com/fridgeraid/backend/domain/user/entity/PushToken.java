package com.fridgeraid.backend.domain.user.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 파일명 : PushToken.java
 * 설명   : 푸시 토큰 (push_tokens 테이블)
 *          - FCM 토큰 하나당 한 행. 같은 기기를 다른 계정이 쓰면 user_id를 바꿔 끼운다.
 *          - 행은 PushTokenRepository.upsert로 만든다.
 *          - created_at, updated_at은 DB 기본값(now())으로 채운다. 공통 BaseTimeEntity는 승주 님이 만들면 상속으로 바꾼다
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
@Entity
@Table(name = "push_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PushToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 512)
	private String token;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private Platform platform;
}
