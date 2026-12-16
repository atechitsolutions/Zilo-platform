package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"), indexes = {
    @Index(columnList = "email"),
    @Index(columnList = "role"),
    @Index(columnList = "enabled")
})
public class User {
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
    public String role = "USER";

    public boolean enabled = true;

    @Column(name = "phone_verified")
    public boolean phoneVerified = false;

    @Column(name = "email_verified")
    public boolean emailVerified = false;

    @Column(name = "created_at")
    public Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    public Instant updatedAt = Instant.now();

    public User() {}
    public User(String n, String e, String p) { name = n; email = e; password = p; }
}
