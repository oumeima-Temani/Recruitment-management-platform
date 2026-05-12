package tn.esprit.spring.project.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.spring.project.models.DemandeExpert;
import tn.esprit.spring.project.models.StatutDemande;
import tn.esprit.spring.project.models.User;

public interface DemandeExpertRepository extends JpaRepository<DemandeExpert, Long> {
    List<DemandeExpert> findByExpert(User expert);
    List<DemandeExpert> findByStatut(StatutDemande statut);
}
