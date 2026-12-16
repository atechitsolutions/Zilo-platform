package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "moderation_cases", indexes = {
    @Index(name = "idx_moderation_queue", columnList = "status,riskLevel,createdAt")
})
public class ModerationCase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "listing_id")
    public Long listingId;

    @Column(name = "user_id")
    public Long userId;

    @Column(name = "report_id")
    public Long reportId;

    @Column(name = "risk_score", precision = 5, scale = 2)
    public BigDecimal riskScore;

    @Column(name = "risk_level", length = 16)
    public String riskLevel;

    @Column(nullable = false, length = 24)
    public String status = "OPEN";

    @Column(name = "assigned_to")
    public Long assignedTo;

    @Column(length = 30)
    public String decision;

    @Column(name = "decision_reason", length = 2000)
    public String decisionReason;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "resolved_at")
    public Instant resolvedAt;

    public ModerationCase() {}
}