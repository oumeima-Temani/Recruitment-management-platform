package tn.esprit.spring.project.service;

import tn.esprit.spring.project.models.OffreEmploi;
import java.util.List;

public interface IOffreEmploiService {
   
    OffreEmploi ajouterOffre(OffreEmploi offre);

    OffreEmploi mettreAJourOffre(Long id, OffreEmploi offre);

    void supprimerOffre(Long id);

    OffreEmploi recupererOffreParId(Long id);

    List<OffreEmploi> recupererToutesLesOffres();
  
}
