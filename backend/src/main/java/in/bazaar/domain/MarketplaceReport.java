package in.bazaar.domain;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="marketplace_reports") public class MarketplaceReport { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;public Long listingId;public Long reporterId;public String reason;public String details;public String status="OPEN";public Instant createdAt=Instant.now();public MarketplaceReport(){} }
