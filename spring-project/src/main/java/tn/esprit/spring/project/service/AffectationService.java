package tn.esprit.spring.project.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.esprit.spring.project.models.Affectation;
import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.DemandeExpert;
import tn.esprit.spring.project.repository.AffectationRepository;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.DemandeExpertRepository;

@Service
public class AffectationService {

    @Autowired
    private AffectationRepository affectationRepo;

    @Autowired
    private CandidatureRepository candidatureRepo;

    @Autowired
    private DemandeExpertRepository demandeRepo;

    @Autowired
    private AuditService auditService;


    /**
     * Affecte un candidat à une demande d'expert :
     *  1) lie la Candidature à la DemandeExpert,
     *  2) stocke aussi directement l'ID de l'expert sur la candidature,
     *  3) incrémente le compteur de candidats affectés sur la demande,
     *  4) crée l'enregistrement d'Affectation.
     */
    public Affectation affecter(Long candidatureId, Long demandeId) {
        Candidature c = candidatureRepo.findById(candidatureId)
            .orElseThrow(() -> new RuntimeException("Candidature introuvable"));
        DemandeExpert d = demandeRepo.findById(demandeId)
            .orElseThrow(() -> new RuntimeException("Demande introuvable"));

        if (d.getNbCandidatsAffectes() >= d.getNombrePlaces()) {
            throw new IllegalStateException("Places épuisées");
        }

        // 1) Lien Candidature et DemandeExpert
        c.setDemandeExpert(d);
        // 2) Stockage explicite de l'expert affecté
        c.setExpertAffecte(d.getExpert());
        candidatureRepo.save(c);

        // 3) Incrément du compteur de la demande
        d.setNbCandidatsAffectes(d.getNbCandidatsAffectes() + 1);
        demandeRepo.save(d);

        // 4) Création de l'enregistrement d'affectation
         Affectation a = new Affectation();
        a.setCandidature(c);
        a.setDemande(d);
        a = affectationRepo.save(a);

        // **5) Audit log**
        auditService.log(
          candidatureId,
          "AFFECTATION_EXPERT",
          "Affectation de la candidature #" + candidatureId
            + " à la demandeExpert #" + demandeId
        );

        return a;
    }

    /**
     * Renvoie toutes les affectations.
     */
    public List<Affectation> findAll() {
        return affectationRepo.findAll();
    }

    /**
     * Supprime toutes les affectations (et remet à zéro expertAffecte sur les candidatures).
     */
    public void deleteAll() {
        // 1) On remet à null expertAffecte sur toutes les candidatures
        candidatureRepo.findAll().stream()
            .filter(c -> c.getExpertAffecte() != null)
            .forEach(c -> {
                c.setExpertAffecte(null);
                c.setDemandeExpert(null);
                candidatureRepo.save(c);
            });

        // 2) On vide la table des affectations
        affectationRepo.deleteAll();
  
        // Audit log global
        auditService.log(
          null,
          "DELETE_ALL_AFFECTATIONS",
          "Suppression de toutes les affectations"
        );
    }
}