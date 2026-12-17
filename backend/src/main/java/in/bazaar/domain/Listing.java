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
    public String listingType = "SALE";

    @Column(name = "category_id")
    public Long categoryId;

    @Column(name = "subcategory_id")
    public Long subcategoryId;

    @Column(length = 120)
    public String brand;

    @Column(length = 120)
    public String model;

    @Column
    public Integer year;

    @Column(length = 30)
    public String fuelType;

    @Column
    public Integer kmDriven;

    @Column
    public Integer ramGb;

    @Column
    public Integer storageGb;

    @Column
    public Integer bhk;

    @Column
    public Double areaSqFt;

    @Column(name = "seller_id")
    public Long sellerId;

    @Column(name = "is_featured")
    public boolean featured = false;

    @Column(name = "is_urgent")
    public boolean urgent = false;

    @Column(name = "view_count")
    public long views = 0;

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

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getConditionLabel() { return conditionLabel; }
    public void setConditionLabel(String conditionLabel) { this.conditionLabel = conditionLabel; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public boolean isNegotiable() { return negotiable; }
    public void setNegotiable(boolean negotiable) { this.negotiable = negotiable; }
    public String getListingType() { return listingType; }
    public void setListingType(String listingType) { this.listingType = listingType; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getSubcategoryId() { return subcategoryId; }
    public void setSubcategoryId(Long subcategoryId) { this.subcategoryId = subcategoryId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isUrgent() { return urgent; }
    public void setUrgent(boolean urgent) { this.urgent = urgent; }
    public long getViews() { return views; }
    public void setViews(long views) { this.views = views; }
    public long getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(long favoriteCount) { this.favoriteCount = favoriteCount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public Instant getExpiresAt() { return expiresAt; }
    public void setExpiresAt(Instant expiresAt) { this.expiresAt = expiresAt; }
    public List<ListingImage> getImages() { return images; }
    public void setImages(List<ListingImage> images) { this.images = images; }
    public ListingLocation getLocation() { return location; }
    public void setLocation(ListingLocation location) { this.location = location; }
}
