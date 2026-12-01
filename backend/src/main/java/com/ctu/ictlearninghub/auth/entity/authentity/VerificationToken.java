package com.ctu.ictlearninghub.auth.entity.authentity;

import com.ctu.ictlearninghub.auth.entity.enums.TokenType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "verification_tokens")
public class VerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @Enumerated(EnumType.STRING)
    private TokenType tokenType;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @Column(nullable = false)
    private boolean used = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private User userId;

    public VerificationToken(){}

    public VerificationToken(User userId, TokenType tokenType){
        this.userId = userId;
        this.tokenType = tokenType;
        this.token = UUID.randomUUID().toString();
        this.used = false;
        this.expiryDate = (tokenType == TokenType.ACCOUNT_VERIFICATION)
                ? LocalDateTime.now().plusHours(24)
                : LocalDateTime.now().plusMinutes(15);
    }
    public boolean isExpired(){
        return !LocalDateTime.now().isBefore(this.expiryDate);
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public TokenType getTokenType() {
        return tokenType;
    }

    public void setTokenType(TokenType tokenType) {
        this.tokenType = tokenType;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }

    public User getUserId() {
        return userId;
    }

    public void setUserId(User userId) {
        this.userId = userId;
    }
}
