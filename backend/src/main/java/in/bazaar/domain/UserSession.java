package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_refresh_sessions", indexes = {
    @Index(name = "idx_refresh_user", columnList = "user_id,revoked_at"),
    @Index(name = "uq_token_hash", columnList = "token_hash", unique = true)
})
public class UserSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 64, unique = true)
    public String tokenHash;

    @Column(name = "device_label", length = 160)
    public String deviceLabel;

    @Column(nullable = false, name = "expires_at")
    public Instant expiresAt;

    @Column(name = "revoked_at")
    public Instant revokedAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public UserSession() {}
}