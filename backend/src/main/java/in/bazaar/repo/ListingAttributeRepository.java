package in.bazaar.repo;

import in.bazaar.domain.ListingAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ListingAttributeRepository extends JpaRepository<ListingAttribute, Long> {
    List<ListingAttribute> findByListingId(Long listingId);
    void deleteByListingId(Long listingId);
}