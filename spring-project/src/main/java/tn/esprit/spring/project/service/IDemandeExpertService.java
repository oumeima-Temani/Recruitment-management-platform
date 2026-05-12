package tn.esprit.spring.project.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.esprit.spring.project.models.DemandeExpert;
import tn.esprit.spring.project.models.StatutDemande;
import tn.esprit.spring.project.models.User;
import tn.esprit.spring.project.repository.DemandeExpertRepository;

@Service
public class IDemandeExpertService implements DemandeExpertService {

    @Autowired
    private DemandeExpertRepository repo;

    @Override
    public DemandeExpert create(DemandeExpert demande) {
        return repo.save(demande);
    }

    @Override
    public List<DemandeExpert> findByExpert(User expert) {
        return repo.findByExpert(expert);
    }

    @Override
    public List<DemandeExpert> findByStatut(StatutDemande statut) {
        return repo.findByStatut(statut);
    }

    @Override
    public DemandeExpert updateStatut(Long demandeId, StatutDemande nouveauStatut) {
        DemandeExpert d = repo.findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));
        d.setStatut(nouveauStatut);
        return repo.save(d);
    }
}
