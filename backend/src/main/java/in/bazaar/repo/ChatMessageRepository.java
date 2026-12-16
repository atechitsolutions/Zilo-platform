package in.bazaar.repo;

import in.bazaar.domain.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findTop200ByConversationIdOrderBySentAtAsc(Long conversationId);
}
