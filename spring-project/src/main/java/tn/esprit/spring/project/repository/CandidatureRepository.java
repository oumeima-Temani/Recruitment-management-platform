package tn.esprit.spring.project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.EtatCandidature;
import tn.esprit.spring.project.models.User;

@Repository
public interface CandidatureRepository extends JpaRepository<Candidature, Long> {
    List<Candidature> findByEtat(EtatCandidature etat);
    List<Candidature> findByDecisionManagerTrue();
    Optional<Candidature> findFirstByEmailAndDecisionManagerTrueAndPropositionEnvoyeeTrue(String email);
    List<Candidature> findByEmailAndDecisionManagerTrue(String email);
    List<Candidature> findByExpertAffecte(User expert);
    Optional<Candidature> findByEmail(String email);
    @Query("select c from Candidature c where c.etat = :etat and c.demandeExpert is null")
    List<Candidature> findAcceptedAndUnassigned(@Param("etat") EtatCandidature etat);
    List<Candidature> findByExpertAffecte_Id(Long expertId);

}
