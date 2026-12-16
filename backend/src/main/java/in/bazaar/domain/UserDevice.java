package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_devices", indexes = {
    @Index(name = "idx_device_user", columnList = "user_id,active"),
    @Index(name = "uq_device_token", columnList = "device_token", unique = true)
})
public class UserDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 512)
    public String deviceToken;

    @Column(nullable = false, length = 20)
    public String platform;

    @Column(nullable = false)
    public boolean active = true;

    @Column(name = "last_seen_at")
    public Instant lastSeenAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public UserDevice() {}
}