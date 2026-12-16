package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "exchange_requests", indexes = {
    @Index(name = "idx_exchange_listing", columnList = "listingId,status")
})
public class ExchangeRequest {
    public enum Status { PENDING, ACCEPTED, REJECTED, COUNTERED, COMPLETED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "listing_id")
    public Long listingId;

    @Column(nullable = false, name = "requester_id")
    public Long requesterId;

    @Column(name = "offered_listing_id")
    public Long offeredListingId;

    @Column(precision = 14, scale = 2, name = "cash_adjustment")
    public BigDecimal cashAdjustment = BigDecimal.ZERO;

    @Column(length = 4000)
    public String description;

    @Column(nullable = false, length = 24)
    public String status = "PENDING";

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public ExchangeRequest() {}
}