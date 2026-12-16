package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "admin_users", uniqueConstraints = {
    @UniqueConstraint(name = "uq_admin_email", columnNames = "email")
}, indexes = {
    @Index(name = "idx_admin_role", columnList = "role")
})
public class AdminUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 120)
    public String name;

    @Column(nullable = false, length = 190)
    public String email;

    @Column(nullable = false)
    public String password;

    @Column(nullable = false, length = 30)
    public String role;

    public boolean enabled = true;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    public AdminUser() {}
}