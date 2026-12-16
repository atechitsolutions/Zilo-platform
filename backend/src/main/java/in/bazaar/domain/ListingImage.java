package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "listing_media", indexes = {
    @Index(name = "idx_listing_media", columnList = {"listing_id","sort_order"})
})
public class ListingImage {
    public enum MediaType { IMAGE, VIDEO, THUMBNAIL, SEQ_360 }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long listingId;

    @Column(nullable = false, length = 20)
    public String mediaType;

    @Column(nullable = false, length = 1000)
    public String storageKey;

    @Column(length = 1500)
    public String publicUrl;

    @Column(length = 100)
    public String mimeType;

    @Column(name = "size_bytes")
    public Long sizeBytes;

    @Column(name = "sort_order")
    public Integer sortOrder = 0;

    @Column(nullable = false, length = 20)
    public String status = "READY";

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public ListingImage() {}
}