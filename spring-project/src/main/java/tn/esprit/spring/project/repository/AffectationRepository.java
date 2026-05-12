package tn.esprit.spring.project.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.spring.project.models.Affectation;
import tn.esprit.spring.project.models.Candidature;

public interface AffectationRepository extends JpaRepository<Affectation, Long> {
    boolean existsByCandidature(Candidature candidature);
}
