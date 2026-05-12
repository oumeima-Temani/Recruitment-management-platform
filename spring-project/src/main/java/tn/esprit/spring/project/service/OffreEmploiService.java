package tn.esprit.spring.project.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import tn.esprit.spring.project.models.OffreEmploi;
import tn.esprit.spring.project.repository.OffreEmploiRepository;

@Service
public class OffreEmploiService implements IOffreEmploiService {

    @Autowired
    private OffreEmploiRepository offreEmploiRepository;

    @Override
    public OffreEmploi ajouterOffre(OffreEmploi offre) {
        return offreEmploiRepository.save(offre);
    }

    @Override
    public OffreEmploi mettreAJourOffre(Long id, OffreEmploi updatedOffre) {
        Optional<OffreEmploi> existingOffreOpt = offreEmploiRepository.findById(id);

        if (existingOffreOpt.isPresent()) {
            OffreEmploi existing = existingOffreOpt.get();

            existing.setTitrePoste(updatedOffre.getTitrePoste());
            existing.setNomEntreprise(updatedOffre.getNomEntreprise());
            existing.setTypeContrat(updatedOffre.getTypeContrat());
            existing.setPays(updatedOffre.getPays());
            existing.setVille(updatedOffre.getVille());
            existing.setNombreCandidats(updatedOffre.getNombreCandidats());
            existing.setNombrePostes(updatedOffre.getNombrePostes());
            existing.setSalaire(updatedOffre.getSalaire());
            existing.setDuree(updatedOffre.getDuree()); 
            existing.setTauxHoraire(updatedOffre.getTauxHoraire()); 
            existing.setDescriptionCourte(updatedOffre.getDescriptionCourte());
            existing.setDescriptionLongue(updatedOffre.getDescriptionLongue());
            existing.setDatePub(updatedOffre.getDatePub());
            existing.setDateExpiration(updatedOffre.getDateExpiration());
            existing.setImage(updatedOffre.getImage());
            existing.setBadge(updatedOffre.getBadge());
            existing.setCompetences(updatedOffre.getCompetences());

            return offreEmploiRepository.save(existing);
        }

        return null;
    }

    @Transactional
    @Override
    public void supprimerOffre(Long id) {
        OffreEmploi offre = offreEmploiRepository.findById(id).orElse(null);
        if (offre != null) {
            offre.getCompetences().clear();
            offreEmploiRepository.save(offre);
            offreEmploiRepository.flush(); //forcer Hibernate à exécuter immédiatement la suppression des compétences avant de supprimer l'offre elle-même.
            offreEmploiRepository.delete(offre);
        }
    }
    
    

    @Override
    public OffreEmploi recupererOffreParId(Long id) {
        return offreEmploiRepository.findById(id).orElse(null);
    }

    @Override
    public List<OffreEmploi> recupererToutesLesOffres() {
        return offreEmploiRepository.findAll();
    }

  

}
