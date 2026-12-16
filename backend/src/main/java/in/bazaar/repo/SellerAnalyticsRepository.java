package in.bazaar.repo;

import in.bazaar.domain.SellerAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface SellerAnalyticsRepository extends JpaRepository<SellerAnalytics, Long> {
    List<SellerAnalytics> findBySellerIdAndMetricDateBetweenOrderByMetricDateAsc(Long sellerId, LocalDate start, LocalDate end);
    List<SellerAnalytics> findBySellerIdAndListingIdAndMetricDateBetweenOrderByMetricDateAsc(Long sellerId, Long listingId, LocalDate start, LocalDate end);
}