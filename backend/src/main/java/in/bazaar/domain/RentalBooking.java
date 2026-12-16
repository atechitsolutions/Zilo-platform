package in.bazaar.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "rental_bookings", indexes = {
    @Index(name = "idx_rental_availability", columnList = "listingId,status,startsAt,endsAt")
})
public class RentalBooking {
    public enum Status { REQUESTED, CONFIRMED, ACTIVE, COMPLETED, CANCELLED, DISPUTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "listing_id")
    public Long listingId;

    @Column(nullable = false, name = "renter_id")
    public Long renterId;

    @Column(nullable = false, name = "owner_id")
    public Long ownerId;

    @Column(nullable = false, name = "starts_at")
    public Instant startsAt;

    @Column(nullable = false, name = "ends_at")
    public Instant endsAt;

    @Column(nullable = false, precision = 14, scale = 2, name = "total_amount")
    public BigDecimal totalAmount;

    @Column(precision = 14, scale = 2, name = "deposit_amount")
    public BigDecimal depositAmount = BigDecimal.ZERO;

    @Column(nullable = false, length = 24)
    public String status = "REQUESTED";

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public RentalBooking() {}
}