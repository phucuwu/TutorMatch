package com.example.tutormatch.repository;

import com.example.tutormatch.entity.PasswordResetToken;
import com.example.tutormatch.entity.User;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.email = :email")
    Optional<User> lockUserByEmail(@Param("email") String email);

    boolean existsByUserIdAndCreatedAtAfter(Long userId, LocalDateTime cutoff);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update PasswordResetToken t
            set t.revokedAt = :now
            where t.user.id = :userId
              and t.usedAt is null
              and t.revokedAt is null
            """)
    int revokeActiveTokensForUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update PasswordResetToken t
            set t.usedAt = :now
            where t.tokenHash = :tokenHash
              and t.usedAt is null
              and t.revokedAt is null
              and t.expiresAt > :now
            """)
    int consumeIfActive(@Param("tokenHash") String tokenHash, @Param("now") LocalDateTime now);

    @EntityGraph(attributePaths = "user")
    Optional<PasswordResetToken> findWithUserByTokenHash(String tokenHash);
}
