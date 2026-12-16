package in.bazaar.repo;

import in.bazaar.domain.UserVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserVerificationRepository extends JpaRepository<UserVerification, Long> {
    List<UserVerification> findByUserIdAndStatus(Long userId, String status);
    UserVerification findByUserIdAndVerificationTypeAndStatus(Long userId, String type, String status);
    boolean existsByUserIdAndVerificationTypeAndStatus(Long userId, String type, String status);
}