package in.bazaar.repo;

import in.bazaar.domain.FraudScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudScoreRepository extends JpaRepository<FraudScore, Long> {
    FraudScore findBySubjectTypeAndSubjectId(String subjectType, Long subjectId);
}