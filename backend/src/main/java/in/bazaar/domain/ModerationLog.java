package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "moderation_logs", indexes = {
    @Index(name = "idx_moderation_log", columnList = "case_id,created_at")
})
public class ModerationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "case_id")
    public Long caseId;

    @Column(nullable = false, name = "moderator_id")
    public Long moderatorId;

    @Column(nullable = false, length = 40)
    public String action;

    @Column(length = 2000)
    public String notes;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public ModerationLog() {}
}