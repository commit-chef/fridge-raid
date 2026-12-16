package com.fridgeraid.backend.domain.user.repository;

import com.fridgeraid.backend.domain.user.entity.PushToken;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 파일명 : PushTokenRepository.java
 * 설명   : push_tokens 테이블 조회·저장
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public interface PushTokenRepository extends JpaRepository<PushToken, Long> {

	/**
	 * 토큰이 없으면 만들고, 있으면 회원·기기 종류·updated_at을 바꾼다. (upsert)
	 * 같은 기기를 다른 계정으로 로그인하면 user_id가 바뀐다.
	 */
	@Modifying
	@Query(value = """
		INSERT INTO push_tokens (user_id, token, platform)
		VALUES (:userId, :token, :platform)
		ON CONFLICT (token) DO UPDATE
		SET user_id = EXCLUDED.user_id, platform = EXCLUDED.platform, updated_at = now()
		""", nativeQuery = true)
	void upsert(@Param("userId")
	UUID userId, @Param("token")
	String token,
		@Param("platform")
		String platform);
}
