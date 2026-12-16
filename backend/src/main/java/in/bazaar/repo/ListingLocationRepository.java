package in.bazaar.repo;

import in.bazaar.domain.ListingLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ListingLocationRepository extends JpaRepository<ListingLocation, Long> {
}