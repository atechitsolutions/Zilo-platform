package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "message_attachments", indexes = {
    @Index(name = "idx_message_attachment", columnList = "message_id")
})
public class MessageAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long messageId;

    @Column(nullable = false, length = 1000)
    public String storageKey;

    @Column(length = 1000)
    public String publicUrl;

    @Column(length = 100)
    public String mimeType;

    @Column(name = "size_bytes")
    public Long sizeBytes;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public MessageAttachment() {}
}