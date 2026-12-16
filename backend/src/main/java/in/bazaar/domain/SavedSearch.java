package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "saved_searches", indexes = {
    @Index(name = "idx_saved_search_user", columnList = "userId,alertsEnabled")
})
public class SavedSearch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long userId;

    @Column(length = 120)
    public String name;

    @Column(length = 255)
    public String queryText;

    @Column(nullable = false, columnDefinition = "JSON")
    public String filtersJson;

    @Column(nullable = false, name = "alerts_enabled")
    public boolean alertsEnabled = true;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public SavedSearch() {}
}