package in.bazaar.repo;
import in.bazaar.domain.PaymentOrder;import org.springframework.data.jpa.repository.JpaRepository;import java.util.Optional;
public interface PaymentOrderRepository extends JpaRepository<PaymentOrder,Long>{Optional<PaymentOrder> findByOrderReferenceAndOwnerEmail(String ref,String email);Optional<PaymentOrder> findByProviderOrderId(String id);}
