package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "admin_roles", uniqueConstraints = {
    @UniqueConstraint(name = "uq_role_code", columnNames = "roleCode")
})
public class AdminRole {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 50, unique = true)
    public String roleCode;

    @Column(nullable = false, length = 120)
    public String roleName;

    @Column(columnDefinition = "TEXT")
    public String description;

    public AdminRole() {}
}