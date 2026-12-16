package in.bazaar.repo;
import in.bazaar.domain.ModuleRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface ModuleRecordRepository extends JpaRepository<ModuleRecord,Long> {
 List<ModuleRecord> findTop200ByModuleNameAndOwnerEmailOrderByCreatedAtDesc(String moduleName,String ownerEmail);
 List<ModuleRecord> findTop200ByModuleNameOrderByCreatedAtDesc(String moduleName);
 Optional<ModuleRecord> findByIdAndModuleName(Long id,String moduleName);
}
