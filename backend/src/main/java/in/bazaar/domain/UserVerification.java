package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_verifications", indexes = {
    @Index(name = "idx_verification_user", columnList = "user_id,status"),
    @Index(name = "idx_verification_type", columnList = "verification_type,status")
})
public class UserVerification {
    public enum VerificationType { MOBILE, EMAIL, IDENTITY, BUSINESS, ADDRESS }
    public enum VerificationStatus { PENDING, VERIFIED, REJECTED, EXPIRED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 40)
    public String verificationType;

    @Column(length = 80)
    public String provider;

    @Column(name = "provider_reference", length = 255)
    public String providerReference;

    @Column(nullable = false, length = 30)
    public String status = "PENDING";

    @Column(name = "verified_at")
    public Instant verifiedAt;

    @Column(name = "expires_at")
    public Instant expiresAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public UserVerification() {}
}