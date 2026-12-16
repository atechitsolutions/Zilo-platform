package in.bazaar.repo;

import in.bazaar.domain.ListingView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ListingViewRepository extends JpaRepository<ListingView, Long> {
    List<ListingView> findByListingIdOrderByViewedAtDesc(Long listingId);
    long countByListingId(Long listingId);
}