package tn.esprit.spring.project.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.EntretienTechnique;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.EntretienTechniqueRepository;

import java.io.UnsupportedEncodingException;
import java.time.LocalDateTime;
import java.util.List;
import java.io.UnsupportedEncodingException;
import jakarta.mail.MessagingException;

@Service
public class EntretienTechniqueService {

    @Autowired
    private EntretienTechniqueRepository entretienRepo;

    @Autowired
    private CandidatureRepository candidatureRepo;

    @Autowired
    private MailService mailService;

    @Autowired
    private AuditService auditService;

    public EntretienTechnique planifierEntretien(Long candidatureId, String lienTest, LocalDateTime date) {
        Candidature candidature = candidatureRepo.findById(candidatureId)
                .orElseThrow(() -> new RuntimeException("Candidature introuvable"));

        EntretienTechnique entretien = new EntretienTechnique(date, lienTest, candidature);
        entretienRepo.save(entretien);

        try {
            String formattedDate = date.toString().replace("T", " à "); // ou utilise un DateTimeFormatter
            mailService.sendTestInvitation(candidature.getEmail(), lienTest, formattedDate);
            System.out.println("Mail envoyé à : " + candidature.getEmail());
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("Erreur envoi mail : " + e.getMessage());
        }

        //Audit log
        auditService.log(
          candidatureId,
          "PLANIFICATION_ENTRETIEN",
          "Test='" + lienTest + "' daté du " + date
        );

        return entretien;
    }

    public List<EntretienTechnique> getEntretiensParCandidature(Long candidatureId) {
        return entretienRepo.findByCandidatureId(candidatureId);
    }

    public void deleteAll() {
    entretienRepo.deleteAll();
    auditService.log(
            null,
            "DELETE_ALL_ENTRETIENS",
            "Suppression de tous les entretiens techniques"
            );
        }
        
}