package in.bazaar.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "business_employees", uniqueConstraints = {
    @UniqueConstraint(name = "uq_business_employee", columnNames = {"businessId","userId"})
})
public class BusinessEmployee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, name = "business_id")
    public Long businessId;

    @Column(nullable = false)
    public Long userId;

    @Column(nullable = false, length = 30)
    public String role;

    @Column(nullable = false)
    public boolean active = true;

    public BusinessEmployee() {}
}