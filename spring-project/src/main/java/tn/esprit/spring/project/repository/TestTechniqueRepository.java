package tn.esprit.spring.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.spring.project.models.TestTechnique;

public interface TestTechniqueRepository extends JpaRepository<TestTechnique, Long> {
}
