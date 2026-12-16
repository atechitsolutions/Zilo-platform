package in.bazaar.repo;

import in.bazaar.domain.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findByListingIdAndBuyerEmail(Long listingId, String buyerEmail);
    Optional<Conversation> findByListingIdAndSellerEmail(Long listingId, String sellerEmail);
    List<Conversation> findByBuyerEmailOrSellerEmailOrderByLastMessageAtDesc(String buyer, String seller);
}
