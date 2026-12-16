package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payments", indexes = {
    @Index(name = "idx_payment_user", columnList = "userId,createdAt"),
    @Index(name = "idx_payment_provider", columnList = {"provider","providerPaymentId"}),
    @Index(name = "uq_order_reference", columnList = "orderReference", unique = true)
})
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 100)
    public String orderReference;

    @Column(nullable = false, length = 30)
    public String provider;

    @Column(length = 150, name = "provider_order_id")
    public String providerOrderId;

    @Column(length = 150, name = "provider_payment_id")
    public String providerPaymentId;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal amount;

    @Column(nullable = false, length = 3)
    public String currency = "INR";

    @Column(nullable = false, length = 24)
    public String status;

    @Column(name = "signature_verified", nullable = false)
    public boolean signatureVerified = false;

    @Column(name = "raw_event_json", columnDefinition = "JSON")
    public String rawEventJson;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public Payment() {}
}