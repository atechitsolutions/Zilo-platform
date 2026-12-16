package in.bazaar.repo;

import in.bazaar.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySellerUserIdAndStatusOrderByCreatedAtDesc(Long sellerUserId, String status);
    double avgRatingBySellerUserId(Long sellerUserId);
    long countBySellerUserIdAndStatus(Long sellerUserId, String status);
}