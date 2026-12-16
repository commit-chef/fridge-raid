package com.fridgeraid.backend.domain.user.repository;

import com.fridgeraid.backend.domain.user.entity.UserWithdrawal;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 파일명 : UserWithdrawalRepository.java
 * 설명   : user_withdrawals 테이블 조회·저장
 * 작성자 : 전혜린
 * 작성일 : 2026-12-16
 */
public interface UserWithdrawalRepository extends JpaRepository<UserWithdrawal, UUID> {}
