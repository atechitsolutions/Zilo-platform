package in.bazaar.repo;

import in.bazaar.domain.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {
    List<Subcategory> findByCategoryIdAndActiveTrue(Long categoryId);
    boolean existsBySlug(String slug);
}