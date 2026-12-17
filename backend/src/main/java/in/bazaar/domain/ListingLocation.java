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

    @Column
    public Double latitude;

    @Column
    public Double longitude;

    @Column(name = "approximate_latitude")
    public Double approximateLatitude;

    @Column(name = "approximate_longitude")
    public Double approximateLongitude;

    @Column(length = 16)
    public String geohash;

    public ListingLocation() {}
}