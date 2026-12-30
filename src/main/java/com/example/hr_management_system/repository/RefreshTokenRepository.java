package com.example.hr_management_system.repository;

import com.example.hr_management_system.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rt
            FROM RefreshToken rt
            WHERE rt.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    void deleteAllByUser_UserId(Long userId);

    void deleteAllByExpiresAtBefore(java.time.LocalDateTime dateTime);

    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query(
            """
                    UPDATE RefreshToken rt
                    SET rt.revoked = true 
                    WHERE rt.tokenFamilyId = :familyId
                    """)
    void revokeTokenFamily(@Param("familyId") UUID familyId);

}
