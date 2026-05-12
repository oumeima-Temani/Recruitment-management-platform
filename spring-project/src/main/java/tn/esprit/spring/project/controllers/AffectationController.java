package tn.esprit.spring.project.controllers;

import java.util.List;
import tn.esprit.spring.project.service.AffectationService;
import tn.esprit.spring.project.models.Affectation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tn.esprit.spring.project.models.Affectation;

@RestController
@RequestMapping("/api/affectations")
@CrossOrigin("*")
public class AffectationController {

  @Autowired
  private AffectationService service;

  @PostMapping
  public ResponseEntity<Affectation> affecter(
    @RequestParam Long candidatureId,
    @RequestParam Long demandeId 
  ) {
    return ResponseEntity.ok(
      service.affecter(candidatureId, demandeId)
    );
  }

  @GetMapping
  public List<Affectation> all() {
    return service.findAll();
  }

    @DeleteMapping("/deleteAll")
    public ResponseEntity<Void> deleteAll() {
        service.deleteAll();
        return ResponseEntity.noContent().build();
    }

}
