package in.bazaar.repo;

import in.bazaar.domain.FraudEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudEventRepository extends JpaRepository<FraudEvent, Long> {
    List<FraudEvent> findBySubjectTypeAndSubjectIdOrderByCreatedAtDesc(String subjectType, Long subjectId);
}