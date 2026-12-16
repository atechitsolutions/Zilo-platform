package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs", indexes = {
    @Index(name = "idx_audit_actor", columnList = "actorUserId,createdAt"),
    @Index(name = "idx_audit_entity", columnList = {"entityType","entityId","createdAt"})
})
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "actor_user_id")
    public Long actorUserId;

    @Column(nullable = false, length = 100)
    public String action;

    @Column(length = 60, name = "entity_type")
    public String entityType;

    @Column(name = "entity_id")
    public Long entityId;

    @Column(length = 64, name = "ip_hash")
    public String ipHash;

    @Column(name = "details_json", columnDefinition = "JSON")
    public String detailsJson;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public AuditLog() {}
}