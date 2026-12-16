package in.bazaar.repo;

import in.bazaar.domain.VideoInspectionSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VideoInspectionSessionRepository extends JpaRepository<VideoInspectionSession, Long> {
    List<VideoInspectionSession> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    List<VideoInspectionSession> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
}