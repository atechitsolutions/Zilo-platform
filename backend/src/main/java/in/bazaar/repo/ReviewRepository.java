package in.bazaar.repo;

import in.bazaar.domain.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySellerUserIdAndStatusOrderByCreatedAtDesc(Long sellerUserId, String status);
    @Query("select coalesce(avg(r.rating), 0) from Review r where r.sellerUserId = :sellerUserId")
    double avgRatingBySellerUserId(@org.springframework.data.repository.query.Param("sellerUserId") Long sellerUserId);
    long countBySellerUserIdAndStatus(Long sellerUserId, String status);
}