package in.bazaar.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="module_records", indexes={@Index(name="idx_module_owner", columnList="moduleName,ownerEmail,createdAt"), @Index(name="idx_module_status", columnList="moduleName,status,createdAt")})
public class ModuleRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false, length=50) public String moduleName;
    @Column(nullable=false, length=190) public String ownerEmail;
    @Column(nullable=false, length=32) public String status="OPEN";
    @Lob @Column(nullable=false, columnDefinition="LONGTEXT") public String payloadJson="{}";
    @Column(nullable=false) public Instant createdAt=Instant.now();
    @Column(nullable=false) public Instant updatedAt=Instant.now();
    public ModuleRecord() {}
}
