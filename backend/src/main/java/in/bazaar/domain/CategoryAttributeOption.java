package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "category_attribute_options", indexes = {
    @Index(name = "idx_attribute_option_attr", columnList = "attribute_id")
})
public class CategoryAttributeOption {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long attributeId;

    @Column(nullable = false, length = 120)
    public String value;

    @Column(name = "sort_order")
    public Integer sortOrder = 0;

    public CategoryAttributeOption() {}
}