package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "business_accounts", indexes = {
    @Index(name = "idx_business_owner", columnList = "ownerUserId")
})
public class BusinessAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "owner_user_id")
    public Long ownerUserId;

    @Column(nullable = false, length = 180, name = "legal_name")
    public String legalName;

    @Column(length = 180, name = "display_name")
    public String displayName;

    @Column(length = 20, name = "gstin")
    public String gstin;

    @Column(nullable = false, length = 24, name = "verification_status")
    public String verificationStatus = "PENDING";

    @Column(nullable = false, length = 24, name = "subscription_status")
    public String subscriptionStatus = "FREE";

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public BusinessAccount() {}
}