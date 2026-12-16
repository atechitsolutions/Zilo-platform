package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_inbox", columnList = {"userId","readAt","createdAt"})
})
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 60)
    public String eventType;

    @Column(nullable = false, length = 180)
    public String title;

    @Column(length = 1000)
    public String body;

    @Column(name = "payload_json", columnDefinition = "JSON")
    public String payloadJson;

    @Column(name = "read_at")
    public Instant readAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Notification() {}
}