package in.bazaar.repo;

import in.bazaar.domain.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    List<UserSession> findByUserIdAndRevokedAtIsNull(Long userId);
    UserSession findByTokenHash(String tokenHash);
    void deleteByUserId(Long userId);
}