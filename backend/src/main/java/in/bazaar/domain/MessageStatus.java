package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "message_status", uniqueConstraints = {
    @UniqueConstraint(name = "uq_message_user", columnNames = {"message_id","user_id"})
}, indexes = {
    @Index(name = "idx_message_status_user", columnList = "user_id,read_at")
})
public class MessageStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long messageId;

    @Column(nullable = false)
    public Long userId;

    @Column(name = "delivered_at")
    public Instant deliveredAt;

    @Column(name = "read_at")
    public Instant readAt;

    public MessageStatus() {}
}