package tn.esprit.spring.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.spring.project.models.EntretienTechnique;

import java.util.List;

public interface EntretienTechniqueRepository extends JpaRepository<EntretienTechnique, Long> {
    List<EntretienTechnique> findByCandidatureId(Long candidatureId);
}
