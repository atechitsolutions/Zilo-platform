package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "promotion_packages")
public class PromotionPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String name;

    @Column(nullable = false, length = 40)
    public String promotionType;

    @Column(nullable = false, precision = 14, scale = 2)
    public BigDecimal price;

    @Column(nullable = false, name = "duration_hours")
    public Integer durationHours;

    @Column(name = "rules_json", columnDefinition = "JSON")
    public String rulesJson;

    @Column(nullable = false)
    public boolean active = true;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public PromotionPackage() {}
}