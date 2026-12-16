package in.bazaar.repo;

import in.bazaar.domain.PromotionOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PromotionOrderRepository extends JpaRepository<PromotionOrder, Long> {
    List<PromotionOrder> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, String status);
    List<PromotionOrder> findByListingIdAndStatusOrderByEndsAtDesc(Long listingId, String status);
}