package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "refunds")
public class Refund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "payment_id")
    public Long paymentId;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(length = 150, name = "provider_refund_id")
    public String providerRefundId;

    @Column(nullable = false, length = 24)
    public String status;

    @Column(length = 500)
    public String reason;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Refund() {}
}