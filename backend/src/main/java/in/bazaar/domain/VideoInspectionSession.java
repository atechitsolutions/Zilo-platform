package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "video_inspection_sessions")
public class VideoInspectionSession {
    public enum Status { REQUESTED, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "listing_id")
    public Long listingId;

    @Column(nullable = false, name = "buyer_id")
    public Long buyerId;

    @Column(nullable = false, name = "seller_id")
    public Long sellerId;

    @Column(name = "scheduled_at")
    public Instant scheduledAt;

    @Column(nullable = false, length = 24)
    public String status = "REQUESTED";

    @Column(length = 120, name = "signalling_room")
    public String signallingRoom;

    @Column(name = "consent_at")
    public Instant consentAt;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public VideoInspectionSession() {}
}