package in.bazaar.domain;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="conversations",uniqueConstraints=@UniqueConstraint(name="uq_conversation_listing_buyer",columnNames={"listingId","buyerEmail"}),indexes={@Index(columnList="buyerEmail,lastMessageAt"),@Index(columnList="sellerEmail,lastMessageAt")})
public class Conversation { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public Long listingId; @Column(nullable=false,length=190) public String buyerEmail; @Column(nullable=false,length=190) public String sellerEmail; @Column(nullable=false,length=20) public String status="OPEN"; public Instant lastMessageAt=Instant.now(); public Instant createdAt=Instant.now(); public Conversation(){} }
