package in.bazaar.repo;

import in.bazaar.domain.RentalBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RentalBookingRepository extends JpaRepository<RentalBooking, Long> {
    List<RentalBooking> findByListingIdAndStatusIn(Long listingId, java.util.List<String> statuses);
}