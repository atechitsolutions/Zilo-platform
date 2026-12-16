package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Entity
@Table(name = "listings", indexes = {
    @Index(columnList = "status,createdAt"),
    @Index(columnList = "city,categoryId"),
    @Index(columnList = "sellerId,status"),
    @Index(columnList = "price"),
    @Index(columnList = "conditionLabel"),
    @Index(columnList = "negotiable")
})
public class Listing {
    public enum Status { DRAFT, PENDING_REVIEW, PUBLISHED, REJECTED, PAUSED, SOLD, EXPIRED, REMOVED }
    public enum Condition { NEW, LIKE_NEW, GOOD, FAIR, POOR }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String title;

    @Column(nullable = false, length = 5000)
    public String description;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal price;

    @Column(nullable = false)
    public String city;

    @Column(length = 100)
    public String state;

    @Column(length = 1000)
    public String imageUrl;

    @Column(length = 50)
    public String conditionLabel;

    @Column(nullable = false, length = 30)
    public String status = "PENDING_REVIEW";

    @Column(nullable = false)
    public boolean negotiable = true;

    @Column(length = 50)
    public String listingType = "SALE"; // SALE, RENT, EXCHANGE

    @Column(name = "category_id")
    public Long categoryId;

    @Column(name = "subcategory_id")
    public Long subcategoryId;

    @Column(name = "seller_id")
    public Long sellerId;

    @Column(name = "is_featured")
    public boolean featured = false;

    @Column(name = "is_urgent")
    public boolean urgent = false;

    @Column(name = "view_count")
    public long viewCount = 0;

    @Column(name = "favorite_count")
    public long favoriteCount = 0;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    @Column(name = "expires_at")
    public Instant expiresAt;

    @Transient
    public List<ListingImage> images;

    @Transient
    public ListingLocation location;

    public Listing() {}
}
