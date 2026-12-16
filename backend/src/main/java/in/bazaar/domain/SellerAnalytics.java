package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "seller_analytics", uniqueConstraints = {
    @UniqueConstraint(name = "uq_seller_metric", columnNames = {"sellerId","listingId","metricDate"})
}, indexes = {
    @Index(name = "idx_analytics_date", columnList = "sellerId,metricDate")
})
public class SellerAnalytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "seller_id")
    public Long sellerId;

    @Column(name = "listing_id")
    public Long listingId;

    @Column(nullable = false, name = "metric_date")
    public LocalDate metricDate;

    @Column(nullable = false, name = "impressions")
    public Long impressions = 0L;

    @Column(nullable = false, name = "views")
    public Long views = 0L;

    @Column(nullable = false, name = "favorites")
    public Long favorites = 0L;

    @Column(nullable = false, name = "inquiries")
    public Long inquiries = 0L;

    @Column(nullable = false, name = "offers")
    public Long offers = 0L;

    @Column(nullable = false, name = "contact_clicks")
    public Long contactClicks = 0L;

    public SellerAnalytics() {}
}