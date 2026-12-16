package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "admin_permissions", uniqueConstraints = {
    @UniqueConstraint(name = "uq_role_permission", columnNames = {"roleCode","permissionCode"})
})
public class AdminPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 50)
    public String roleCode;

    @Column(nullable = false, length = 100)
    public String permissionCode;

    public AdminPermission() {}
}