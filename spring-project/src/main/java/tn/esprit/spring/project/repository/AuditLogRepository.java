package tn.esprit.spring.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.spring.project.models.AuditLog;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByCandidatureIdOrderByTimestampDesc(Long candidatureId);
}
