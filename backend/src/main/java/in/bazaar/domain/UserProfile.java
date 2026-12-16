package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "user_profiles", indexes = {
    @Index(name = "idx_profile_city", columnList = "city"),
    @Index(name = "idx_profile_user", columnList = "user_id")
})
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    public User user;

    @Column(length = 120)
    public String displayName;

    @Column(length = 1000)
    public String avatarUrl;

    @Column(length = 1000)
    public String bio;

    @Column(name = "phone_e164", length = 20)
    public String phoneE164;

    @Column(length = 100)
    public String city;

    @Column(length = 100)
    public String state;

    @Column(name = "public_location_lat", precision = 10, scale = 7)
    public Double publicLocationLat;

    @Column(name = "public_location_lng", precision = 10, scale = 7)
    public Double publicLocationLng;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public UserProfile() {}
}