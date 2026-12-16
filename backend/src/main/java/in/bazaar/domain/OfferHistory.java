package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "offer_history", indexes = {
    @Index(name = "idx_offer_history", columnList = "offer_id,created_at")
})
public class OfferHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long offerId;

    @Column(nullable = false)
    public Long actorUserId;

    @Column(nullable = false, length = 24)
    public String action;

    @Column(precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(length = 500)
    public String note;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public OfferHistory() {}
}