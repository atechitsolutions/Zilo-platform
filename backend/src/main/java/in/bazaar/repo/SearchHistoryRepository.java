package in.bazaar.repo;

import in.bazaar.domain.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {
    List<SearchHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<SearchHistory> findTop200ByOrderByCreatedAtDesc();
    void deleteByUserId(Long userId);
}