package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "fraud_events", indexes = {
    @Index(name = "idx_fraud_subject", columnList = "subjectType,subjectId,createdAt")
})
public class FraudEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 20, name = "subject_type")
    public String subjectType;

    @Column(nullable = false, name = "subject_id")
    public Long subjectId;

    @Column(nullable = false, length = 60, name = "signal_type")
    public String signalType;

    @Column(precision = 5, scale = 2, name = "score")
    public BigDecimal score;

    @Column(name = "evidence_json", columnDefinition = "JSON")
    public String evidenceJson;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public FraudEvent() {}
}