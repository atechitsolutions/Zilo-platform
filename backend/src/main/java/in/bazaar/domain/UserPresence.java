package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_presence", uniqueConstraints = {
    @UniqueConstraint(columnNames = "user_id")
})
public class UserPresence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public Long userId;

    @Column(nullable = false, length = 20)
    public String status = "OFFLINE";

    @Column(name = "last_seen_at")
    public Instant lastSeenAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public UserPresence() {}
}