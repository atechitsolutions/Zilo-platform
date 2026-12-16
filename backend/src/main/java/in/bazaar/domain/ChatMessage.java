package in.bazaar.domain;
import jakarta.persistence.*;import java.time.Instant;
@Entity @Table(name="chat_messages",indexes=@Index(columnList="conversationId,sentAt"))
public class ChatMessage { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(nullable=false) public Long conversationId; @Column(nullable=false,length=190) public String senderEmail; @Column(nullable=false,length=5000) public String body; @Column(nullable=false,length=20) public String messageType="TEXT"; public Instant sentAt=Instant.now(); public Instant readAt; public ChatMessage(){} }
