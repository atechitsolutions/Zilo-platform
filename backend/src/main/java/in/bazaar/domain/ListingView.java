package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "listing_views", indexes = {
    @Index(name = "idx_listing_view_time", columnList = {"listing_id","viewed_at"}),
    @Index(name = "idx_viewer", columnList = {"viewer_user_id","viewed_at"})
})
public class ListingView {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long listingId;

    @Column(name = "viewer_user_id")
    public Long viewerUserId;

    @Column(name = "anonymous_hash", length = 64)
    public String anonymousHash;

    @Column(name = "viewed_at")
    public Instant viewedAt = Instant.now();

    public ListingView() {}
}