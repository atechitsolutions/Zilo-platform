package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "category_attributes", indexes = {
    @Index(name = "idx_attribute_category", columnList = "category_id"),
    @Index(name = "uq_category_attribute", columnList = {"category_id","attribute_key"}, unique = true)
})
public class CategoryAttribute {
    public enum InputType { TEXT, NUMBER, BOOLEAN, SELECT, DATE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long categoryId;

    @Column(nullable = false, length = 100)
    public String attributeKey;

    @Column(nullable = false, length = 120)
    public String label;

    @Column(nullable = false, length = 30)
    public String inputType;

    @Column(nullable = false)
    public boolean required = false;

    @Column(nullable = false)
    public boolean filterable = false;

    @Column(length = 1000, columnDefinition = "JSON")
    public String optionsJson;

    @Column(name = "sort_order")
    public Integer sortOrder = 0;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public CategoryAttribute() {}
}