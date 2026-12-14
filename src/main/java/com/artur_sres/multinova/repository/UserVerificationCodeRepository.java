package com.artur_sres.multinova.repository;

import com.artur_sres.multinova.domain.UserVerificationCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface UserVerificationCodeRepository extends JpaRepository<UserVerificationCode, Long> {
    Optional<UserVerificationCode> findByUserId(Long userId);
    Optional<UserVerificationCode> findByUserIdAndPurpose(Long userId, String purpose);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<UserVerificationCode> findLockedByUserIdAndPurpose(Long userId, String purpose);
}
