package tn.esprit.spring.project.service;

import java.util.List;

import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.EtatCandidature;
import tn.esprit.spring.project.models.Projet;

public interface ICandidatureService {

    Candidature getCandidatureById(Long id);
    Candidature updateEtat(Long id, EtatCandidature nouvelEtat);
    void deleteCandidature(Long id);
    Candidature saveCandidature(Candidature candidature);
    List<Candidature> getAllCandidatures(); 
    List<Candidature> getByEtat(EtatCandidature etat);
    List<Candidature> getCandidaturesValideesParManager();
    Candidature affecterAProjet(Long idCandidature, Projet projet);

}

