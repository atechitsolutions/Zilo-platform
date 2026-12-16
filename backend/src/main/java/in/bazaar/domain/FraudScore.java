package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "fraud_scores", uniqueConstraints = {
    @UniqueConstraint(name = "uq_fraud_score_subject", columnNames = {"subjectType","subjectId"})
})
public class FraudScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 20, name = "subject_type")
    public String subjectType;

    @Column(nullable = false, name = "subject_id")
    public Long subjectId;

    @Column(nullable = false, precision = 5, scale = 2)
    public BigDecimal score;

    @Column(nullable = false, length = 16, name = "risk_level")
    public String riskLevel;

    @Column(name = "calculated_at")
    public Instant calculatedAt = Instant.now();

    public FraudScore() {}
}