package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(columnNames = {"userId","listingId"}), indexes = {
    @Index(columnList = "userId,createdAt")
})
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false)
    public Long listingId;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Favorite() {}
    public Favorite(Long u, Long l) { userId = u; listingId = l; }
}
