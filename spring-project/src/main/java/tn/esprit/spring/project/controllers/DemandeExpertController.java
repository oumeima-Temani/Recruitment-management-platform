package tn.esprit.spring.project.controllers;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.annotation.security.PermitAll;
import tn.esprit.spring.project.models.*;
import tn.esprit.spring.project.repository.DemandeExpertRepository;
import tn.esprit.spring.project.repository.DemandeExpertRepository;
import tn.esprit.spring.project.repository.UserRepository;
import tn.esprit.spring.project.service.DemandeExpertService;


@RestController
@RequestMapping("/api/demandes-expert")
@CrossOrigin(origins = "*")
public class DemandeExpertController {

    @Autowired
    private DemandeExpertService service;

    @Autowired
    private DemandeExpertRepository demandeRepository;

    @Autowired
    private UserRepository userRepo;

    // Créer une demande
    @PostMapping
    @PermitAll // juste pour tester
    public ResponseEntity<DemandeExpert> create(@RequestBody DemandeExpert dto) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User expert = userRepo.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("Expert introuvable"));
        dto.setExpert(expert);
        dto.setStatut(StatutDemande.OPEN);
        return ResponseEntity.ok(service.create(dto));
    }


    // Mes demandes
    @PermitAll
    @GetMapping("/mesDemandes")
    public ResponseEntity<List<DemandeExpert>> mesDemandes(Principal principal) {
        User expert = userRepo.findByUsername(principal.getName())
            .orElseThrow(() -> new RuntimeException("Expert introuvable"));
        return ResponseEntity.ok(service.findByExpert(expert));
    }


    // Demandes en attente (RH)
    @GetMapping("/open")
    public List<DemandeExpertReponse> getOpenDemandes() {
        return demandeRepository.findByStatut(StatutDemande.OPEN)
            .stream()
            .map(DemandeExpertReponse::new)
            .collect(Collectors.toList());
    }


    // Modifier le statut (RH)
    @PermitAll
    @PutMapping("/{id}/status")
    public ResponseEntity<DemandeExpert> changeStatus(
            @PathVariable Long id,
            @RequestParam StatutDemande statut
    ) {
        return ResponseEntity.ok(service.updateStatut(id, statut));
    }
}
