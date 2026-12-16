package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "subscriptions", indexes = {
    @Index(name = "idx_subscription_business", columnList = "businessId,status")
})
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "business_id")
    public Long businessId;

    @Column(nullable = false, length = 60, name = "plan_code")
    public String planCode;

    @Column(nullable = false, length = 24)
    public String status;

    @Column(name = "starts_at")
    public Instant startsAt;

    @Column(name = "ends_at")
    public Instant endsAt;

    @Column(length = 150, name = "provider_subscription_id")
    public String providerSubscriptionId;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Subscription() {}
}