package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "search_history", indexes = {
    @Index(name = "idx_search_created", columnList = "created_at"),
    @Index(name = "idx_search_user", columnList = "user_id,created_at")
})
public class SearchHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id")
    public Long userId;

    @Column(length = 500, name = "query_text")
    public String queryText;

    @Column(columnDefinition = "JSON", name = "filters_json")
    public String filtersJson;

    @Column(nullable = false, name = "result_count")
    public Integer resultCount = 0;

    @Column(length = 64, name = "session_hash")
    public String sessionHash;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public SearchHistory() {}
}