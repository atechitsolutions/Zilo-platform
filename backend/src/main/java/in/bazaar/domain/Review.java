package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "listing_reviews", indexes = {
    @Index(name = "idx_review_seller", columnList = "sellerUserId,status,createdAt"),
    @Index(name = "uq_review_transaction", columnList = {"transactionReference","reviewerUserId"}, unique = true)
})
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long listingId;

    @Column(nullable = false)
    public Long reviewerUserId;

    @Column(nullable = false)
    public Long sellerUserId;

    @Column(nullable = false)
    public Integer rating;

    @Column(length = 2000)
    public String reviewText;

    @Column(nullable = false, length = 20)
    public String status = "PENDING";

    @Column(name = "transaction_reference", length = 100)
    public String transactionReference;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Review() {}
}