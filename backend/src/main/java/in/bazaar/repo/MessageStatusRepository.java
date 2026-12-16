package in.bazaar.repo;

import in.bazaar.domain.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageStatusRepository extends JpaRepository<MessageStatus, Long> {
    List<MessageStatus> findByMessageId(Long messageId);
    MessageStatus findByMessageIdAndUserId(Long messageId, Long userId);
}