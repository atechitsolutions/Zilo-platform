package in.bazaar.repo;

import in.bazaar.domain.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {
    @Query("select l from Listing l where l.status='PUBLISHED' and (:q is null or lower(l.title) like lower(concat('%',:q,'%')) or lower(l.description) like lower(concat('%',:q,'%'))) and (:city is null or lower(l.city)=lower(:city)) and (:cat is null or l.categoryId=:cat)")
    List<Listing> search(@Param("q")String q,@Param("city")String city,@Param("cat")Long categoryId);

    @Query("select l from Listing l where l.status='PUBLISHED' and (:q is null or lower(l.title) like lower(concat('%',:q,'%')) or lower(l.description) like lower(concat('%',:q,'%'))) and (:city is null or lower(l.city)=lower(:city)) and (:categoryId is null or l.categoryId=:categoryId) and (:minPrice is null or l.price>=:minPrice) and (:maxPrice is null or l.price<=:maxPrice)")
    List<Listing> searchListings(@Param("q")String q,@Param("city")String city,@Param("categoryId")Long categoryId,@Param("minPrice")BigDecimal minPrice,@Param("maxPrice")BigDecimal maxPrice);

    List<Listing> findByStatusOrderByCreatedAtDesc(String status);
    List<Listing> findBySellerIdOrderByCreatedAtDesc(Long sellerId);
    long countByStatus(String status);
    Optional<Listing> findByIdAndStatus(Long id, String status);
}