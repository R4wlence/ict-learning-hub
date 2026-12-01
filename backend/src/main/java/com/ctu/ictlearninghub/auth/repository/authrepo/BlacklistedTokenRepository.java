package com.ctu.ictlearninghub.auth.repository.authrepo;

import com.ctu.ictlearninghub.auth.entity.authentity.BlacklistedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Long> {
    boolean existsByToken(String token);
    void deleteAllByExpiresAtBefore(LocalDateTime expiresAt);
}
