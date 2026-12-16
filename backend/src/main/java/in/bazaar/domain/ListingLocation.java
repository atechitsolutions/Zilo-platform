package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "listing_locations", indexes = {
    @Index(name = "idx_location_geo", columnList = "approximate_latitude,approximate_longitude")
})
public class ListingLocation {
    @Id
    @Column(name = "listing_id")
    public Long listingId;

    @Column(precision = 10, scale = 7)
    public Double latitude;

    @Column(precision = 10, scale = 7)
    public Double longitude;

    @Column(name = "approximate_latitude", precision = 10, scale = 7)
    public Double approximateLatitude;

    @Column(name = "approximate_longitude", precision = 10, scale = 7)
    public Double approximateLongitude;

    @Column(length = 16)
    public String geohash;

    public ListingLocation() {}
}