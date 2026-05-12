package tn.esprit.spring.project.service;

import java.util.List;
import tn.esprit.spring.project.models.DemandeExpert;
import tn.esprit.spring.project.models.StatutDemande;
import tn.esprit.spring.project.models.User;

public interface DemandeExpertService {
    DemandeExpert create(DemandeExpert demande);
    List<DemandeExpert> findByExpert(User expert);
    List<DemandeExpert> findByStatut(StatutDemande statut);
    DemandeExpert updateStatut(Long demandeId, StatutDemande nouveauStatut);
}
