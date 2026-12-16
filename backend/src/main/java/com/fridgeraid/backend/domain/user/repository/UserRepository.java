package com.fridgeraid.backend.domain.user.repository;

import com.fridgeraid.backend.domain.user.entity.User;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * 파일명 : UserRepository.java
 * 설명   : users 테이블 조회·저장
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public interface UserRepository extends JpaRepository<User, UUID> {

	/**
	 * 회원이 없을 때만 만든다. (INSERT ... ON CONFLICT DO NOTHING)
	 * 동시에 두 번 불러도 한 행만 생긴다.
	 *
	 * @return 새로 만들었으면 1, 이미 있으면 0
	 */
	@Modifying
	@Query(value = """
		INSERT INTO users (id, email, nickname, provider)
		VALUES (:id, :email, :nickname, :provider)
		ON CONFLICT (id) DO NOTHING
		""", nativeQuery = true)
	int insertIfAbsent(@Param("id")
	UUID id, @Param("email")
	String email,
		@Param("nickname")
		String nickname, @Param("provider")
		String provider);
}
