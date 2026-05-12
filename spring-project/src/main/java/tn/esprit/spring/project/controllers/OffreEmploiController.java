package tn.esprit.spring.project.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.project.models.OffreEmploi;
import tn.esprit.spring.project.models.OffreWithCandidatureCount;
import tn.esprit.spring.project.models.TypeContrat;
import tn.esprit.spring.project.service.IOffreEmploiService;
import tn.esprit.spring.project.repository.OffreEmploiRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/offres")
@CrossOrigin(origins = "*")
public class OffreEmploiController {
    @Autowired
    private IOffreEmploiService offreEmploiService;

    @Autowired
    private OffreEmploiRepository offreEmploiRepository;

    @Autowired
    private IOffreEmploiService offreService;


    // Ajouter une offre d'emploi  : ok
    @PostMapping
    public ResponseEntity<OffreEmploi> ajouterOffre(@RequestBody OffreEmploi offre) {
        OffreEmploi nouvelleOffre = offreEmploiService.ajouterOffre(offre);
        return new ResponseEntity<>(nouvelleOffre, HttpStatus.CREATED);
    }

    // Mettre à jour une offre  : ok
    @PutMapping("/{id}")
    public ResponseEntity<OffreEmploi> mettreAJourOffre(@PathVariable Long id, @RequestBody OffreEmploi offre) {
        OffreEmploi miseAJour = offreEmploiService.mettreAJourOffre(id, offre);
        if (miseAJour != null) {
            return ResponseEntity.ok(miseAJour);
        }
        return ResponseEntity.notFound().build();
    }

    // Supprimer une offre  : ok
    @DeleteMapping("/{id}")
    public void supprimerOffre(@PathVariable Long id) {
        offreService.supprimerOffre(id);
    }


    // Récupérer une offre par ID  : ok
    @GetMapping("/{id}")
    public ResponseEntity<OffreEmploi> recupererOffreParId(@PathVariable Long id) {
        OffreEmploi offre = offreEmploiService.recupererOffreParId(id);
        if (offre != null) {
            return ResponseEntity.ok(offre);
        }
        return ResponseEntity.notFound().build();
    }

    // Récupérer toutes les offres  : ok
    @GetMapping
    public ResponseEntity<List<OffreEmploi>> recupererToutesLesOffres() {
        List<OffreEmploi> offres = offreEmploiService.recupererToutesLesOffres();
        return ResponseEntity.ok(offres);
    }


    //filtrage : ok

    @GetMapping("/filtrer")
    public List<OffreEmploi> filtrerOffres(
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String ville,
            @RequestParam(required = false) String competence,
            @RequestParam(required = false) TypeContrat typeContrat) {

        return offreEmploiRepository.findAll().stream()
            .filter(o -> titre == null || o.getTitrePoste().toLowerCase().contains(titre.toLowerCase()))
            .filter(o -> ville == null || o.getVille().equalsIgnoreCase(ville))
            .filter(o -> typeContrat == null || o.getTypeContrat() == typeContrat)
            .filter(o -> competence == null || 
                o.getCompetences().stream().anyMatch(c -> c.toLowerCase().contains(competence.toLowerCase())))
            .collect(Collectors.toList());
    }

    
    //afficher les offres triées ( dashboard )
    @GetMapping("/recommended")
    public ResponseEntity<List<OffreWithCandidatureCount>> getRecommendedOffers() {
        List<OffreWithCandidatureCount> offres = offreEmploiRepository.findTopOffresByCandidatures();
        return ResponseEntity.ok(offres);
    }
    

}