package in.bazaar.repo;

import in.bazaar.domain.CategoryAttribute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CategoryAttributeRepository extends JpaRepository<CategoryAttribute, Long> {
    List<CategoryAttribute> findByCategoryIdOrderBySortOrderAsc(Long categoryId);
    boolean existsByCategoryIdAndAttributeKey(Long categoryId, String attributeKey);
}