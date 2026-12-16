package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "listing_attributes", indexes = {
    @Index(name = "uq_listing_attribute", columnList = {"listing_id","attribute_id"}, unique = true),
    @Index(name = "idx_listing_attr_lookup", columnList = "attribute_id,value_text(100)")
})
public class ListingAttribute {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public Long listingId;

    @Column(nullable = false)
    public Long attributeId;

    @Column(length = 4000)
    public String valueText;

    @Column(precision = 18, scale = 4)
    public BigDecimal valueNumber;

    @Column(columnDefinition = "JSON")
    public String valueJson;

    public ListingAttribute() {}
}