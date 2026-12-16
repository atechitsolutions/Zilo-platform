package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "promotion_orders", indexes = {
    @Index(name = "idx_promotion_listing", columnList = {"listingId","status","endsAt"})
})
public class PromotionOrder {
    public enum Status { CREATED, ACTIVE, EXPIRED, CANCELLED, REFUNDED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "user_id")
    public Long userId;

    @Column(nullable = false, name = "listing_id")
    public Long listingId;

    @Column(nullable = false, name = "package_id")
    public Long packageId;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(nullable = false, length = 24)
    public String status = "CREATED";

    @Column(name = "starts_at")
    public Instant startsAt;

    @Column(name = "ends_at")
    public Instant endsAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public PromotionOrder() {}
}