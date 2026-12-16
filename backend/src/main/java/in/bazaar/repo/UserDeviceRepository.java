package in.bazaar.repo;

import in.bazaar.domain.UserDevice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserDeviceRepository extends JpaRepository<UserDevice, Long> {
    List<UserDevice> findByUserIdAndActiveTrue(Long userId);
    boolean existsByDeviceToken(String deviceToken);
}