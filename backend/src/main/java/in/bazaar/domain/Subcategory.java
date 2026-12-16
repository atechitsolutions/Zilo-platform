package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "subcategories", indexes = {
    @Index(name = "idx_subcategory_category", columnList = "category_id,active"),
    @Index(name = "idx_subcategory_slug", columnList = "slug", unique = true)
})
public class Subcategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long categoryId;

    @Column(nullable = false, length = 120)
    public String name;

    @Column(nullable = false, length = 140, unique = true)
    public String slug;

    @Column(length = 80)
    public String icon;

    @Column(nullable = false)
    public boolean active = true;

    @Column(name = "sort_order")
    public Integer sortOrder = 0;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Subcategory() {}
    public Subcategory(Long categoryId, String name, String slug, String icon) {
        this.categoryId = categoryId;
        this.name = name;
        this.slug = slug;
        this.icon = icon;
    }
}