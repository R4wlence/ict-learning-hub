package com.ctu.ictlearninghub.auth.repository.authrepo;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    Optional<VerificationToken> findByTokenAndTokenType(String token, TokenType tokenType);
    void deleteAllByUserId(User user);
    void deleteAllByUserIdAndTokenType(User user, TokenType tokenType);
}
