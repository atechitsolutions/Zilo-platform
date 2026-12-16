package in.bazaar.repo;

import in.bazaar.domain.ListingImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ListingImageRepository extends JpaRepository<ListingImage, Long> {
    List<ListingImage> findByListingIdOrderBySortOrderAsc(Long listingId);
    List<ListingImage> findByListingIdAndMediaTypeOrderBySortOrderAsc(Long listingId, String mediaType);
    void deleteByListingId(Long listingId);
}