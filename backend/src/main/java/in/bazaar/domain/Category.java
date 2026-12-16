package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "categories", indexes = {
    @Index(name = "idx_category_parent", columnList = "parent_id,active"),
    @Index(name = "idx_category_slug", columnList = "slug", unique = true)
})
public class Category {
    public enum CategoryType { PRODUCT, SERVICE, RENTAL, JOB }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "parent_id")
    public Long parentId;

    @Column(nullable = false, length = 120)
    public String name;

    @Column(nullable = false, length = 140, unique = true)
    public String slug;

    @Column(length = 80)
    public String icon;

    @Column(name = "category_type", length = 20)
    public String categoryType = "PRODUCT";

    @Column(nullable = false)
    public boolean active = true;

    @Column(name = "sort_order")
    public Integer sortOrder = 0;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public Category() {}
    public Category(String name, String slug, String icon) {
        this.name = name;
        this.slug = slug;
        this.icon = icon;
    }
}
