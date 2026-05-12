package tn.esprit.spring.project.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.project.models.EntretienTechnique;
import org.springframework.mail.SimpleMailMessage;
import tn.esprit.spring.project.service.EntretienTechniqueService;
import tn.esprit.spring.project.service.MailService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/entretiens")
@CrossOrigin(origins = "*")
public class EntretienTechniqueController {

    @Autowired
    private EntretienTechniqueService entretienService;

    @Autowired
    private MailService mailService;

    @PostMapping("/planifier")
    public ResponseEntity<EntretienTechnique> planifierEntretien(@RequestBody Map<String, String> payload) {
        Long candidatureId = Long.parseLong(payload.get("candidatureId"));
        String lienTest = payload.get("lienTest");
        LocalDateTime dateEntretien = LocalDateTime.parse(payload.get("dateEntretien"));
    
        EntretienTechnique entretien = entretienService.planifierEntretien(candidatureId, lienTest, dateEntretien);
        return ResponseEntity.ok(entretien); // L’email sera envoyé automatiquement depuis le service
    }
    
    @GetMapping("/par-candidature/{id}")
    public ResponseEntity<List<EntretienTechnique>> getByCandidature(@PathVariable Long id) {
        return ResponseEntity.ok(entretienService.getEntretiensParCandidature(id));
    }


    @DeleteMapping("/deleteAll")
    public ResponseEntity<Void> deleteAll() {
        entretienService.deleteAll();          // on délègue au service
        return ResponseEntity.noContent().build();
    }
    

    
    // Envoi de l'email avec le lien du test et la date de l'entretien
  //  @PostMapping("/test")
  //  public ResponseEntity<String> sendTestLinkEmail(
 //           @RequestParam String toEmail,
  //          @RequestParam String testLink,
  //          @RequestParam String date
  //  )
  //   {
   //     System.out.println("Envoi email déclenché à " + toEmail); 

   //     try {
    //        // Envoi de l'email stylisé (HTML) via la méthode déjà créée
    //        mailService.sendTestInvitation(toEmail, testLink, date);
    
    //        return ResponseEntity.ok("Email envoyé avec succès !");
   //     } catch (Exception e) {
    //        e.printStackTrace();
    //        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
     //               .body("Erreur lors de l'envoi de l'email : " + e.getMessage());
    //    }
   // }
    

}
