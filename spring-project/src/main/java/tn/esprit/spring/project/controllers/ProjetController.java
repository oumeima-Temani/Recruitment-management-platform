package tn.esprit.spring.project.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.esprit.spring.project.models.Projet;
import tn.esprit.spring.project.service.ProjetService;

@RestController
@RequestMapping("/api/projets")
@CrossOrigin("*")
public class ProjetController {

    @Autowired
    private ProjetService projetService;

 @GetMapping
    public List<Projet> getAllProjets() {
        return projetService.getAllProjets();
    }

    //get project by id
    @GetMapping("/{id}")
    public ResponseEntity<Projet> getProjetById(@PathVariable Long id) {
        Optional<Projet> projet = projetService.getProjetById(id);
        return projet.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    //ajouter nv projet
    @PostMapping
    public Projet createProjet(@RequestBody Projet projet) {
        return projetService.saveProjet(projet);
    }

    //Update projet
    @PutMapping("/{id}")
    public ResponseEntity<Projet> updateProjet(@PathVariable Long id, @RequestBody Projet updatedProjet) {
        Optional<Projet> projetOpt = projetService.getProjetById(id);
        if (projetOpt.isPresent()) {
            Projet projet = projetOpt.get();
            projet.setTitre(updatedProjet.getTitre());
            projet.setTechnologies(updatedProjet.getTechnologies());
            projet.setChefProjet(updatedProjet.getChefProjet());
            projet.setDateDebut(updatedProjet.getDateDebut());
            projet.setDescription(updatedProjet.getDescription());
            return ResponseEntity.ok(projetService.saveProjet(projet));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    //supp projet 
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProjet(@PathVariable Long id) {
        if (projetService.getProjetById(id).isPresent()) {
            projetService.deleteProjet(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
