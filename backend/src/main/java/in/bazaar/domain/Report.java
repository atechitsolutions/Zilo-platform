package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reports", indexes = {
    @Index(name = "idx_report_queue", columnList = "status,createdAt"),
    @Index(name = "idx_report_target", columnList = "targetType,targetId")
})
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long reporterId;

    @Column(nullable = false, length = 20)
    public String targetType;

    @Column(nullable = false)
    public Long targetId;

    @Column(nullable = false, length = 80)
    public String reason;

    @Column(length = 4000)
    public String details;

    @Column(nullable = false, length = 24)
    public String status = "OPEN";

    @Column(name = "assigned_to")
    public Long assignedTo;

    @Column(length = 2000)
    public String resolution;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Report() {}
}