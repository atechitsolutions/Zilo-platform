package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "offers", indexes = {
    @Index(name = "idx_offer_listing", columnList = "listingId,status"),
    @Index(name = "idx_offer_parties", columnList = "buyerId,sellerId,createdAt")
})
public class Offer {
    public enum Status { PENDING, COUNTERED, ACCEPTED, REJECTED, EXPIRED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long listingId;

    @Column(nullable = false)
    public Long buyerId;

    @Column(nullable = false)
    public Long sellerId;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(precision = 14, scale = 2)
    public BigDecimal counterAmount;

    @Column(nullable = false, length = 24)
    public String status = "PENDING";

    @Column(name = "expires_at")
    public Instant expiresAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public Offer() {}
}
