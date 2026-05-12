package tn.esprit.spring.project.service;


import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.ERole;
import tn.esprit.spring.project.models.EtatCandidature;
import tn.esprit.spring.project.models.OffreEmploi;
import tn.esprit.spring.project.models.Projet;
import tn.esprit.spring.project.models.Role;
import tn.esprit.spring.project.models.User;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.EntretienTechniqueRepository;
import tn.esprit.spring.project.repository.OffreEmploiRepository;
import tn.esprit.spring.project.repository.UserRepository;

@Service
public class CandidatureService implements ICandidatureService {

    @Autowired
    private CandidatureRepository candidatureRepository;

    @Autowired
    private OffreEmploiRepository offreEmploiRepository;

    @Autowired
    private MailService mailService;

    @Autowired
    private EntretienTechniqueRepository entretienRepository;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private AuditService auditService;

    // on injecte RuntimeService pour déclencher Camunda**
    @Autowired
    private RuntimeService runtimeService;

    // Pour appeler Flask en JSON
    private final RestTemplate restTemplate = new RestTemplate();
    private final String FLASK_URL = "http://localhost:5051/analyze";
    // ← assurez-vous que c’est bien l’URL de votre matching_service.py

    /**
     * Crée et sauve une nouvelle Candidature : 
     *   1. Extrait le texte du CV (PDF → String)
     *   2. Récupère l'offre en base (par posteSouhaite)
     *   3. Construit jobText (titre+descriptions+compétences)
     *   4. Appelle Flask (/analyze) pour récupérer le score
     *   5. Stocke le score dans candidature.score, définit l'état initial
     *   6. Démarre une instance Camunda en injectant la variable "score"
     *   7. Sauve l’ID du process dans la candidature, puis sauvegarde final en base
     */
    @Transactional
    public Candidature createCandidatureWithMatching(
            String posteSouhaite,
            String nomComplet,
            String email,
            String telephone,
            String lieuResidence,
            String lettreMotivation,
            MultipartFile cvFile
    ) throws IOException {

        // 1. Extraction du texte brut du CV (PDF → String)
        PDDocument document = PDDocument.load(cvFile.getInputStream());
        PDFTextStripper pdfStripper = new PDFTextStripper();
        String cvText = pdfStripper.getText(document);
        document.close();

        // 2. Récupérer l’offre correspondante (par titre de poste)
        OffreEmploi offre = offreEmploiRepository.findByTitrePoste(posteSouhaite);
        if (offre == null) {
            throw new RuntimeException("Aucune OffreEmploi trouvée pour le poste : " + posteSouhaite);
        }

        // 3. Construire dynamiquement le jobText (titre + courtes/longues descriptions + compétences)
        StringBuilder sb = new StringBuilder();
        if (offre.getTitrePoste() != null) {
            sb.append(offre.getTitrePoste()).append(" ");
        }
        if (offre.getDescriptionCourte() != null) {
            sb.append(offre.getDescriptionCourte()).append(" ");
        }
        if (offre.getDescriptionLongue() != null) {
            sb.append(offre.getDescriptionLongue()).append(" ");
        }
        if (offre.getCompetences() != null) {
            offre.getCompetences().forEach(comp -> sb.append(comp).append(" "));
        }
        String jobText = sb.toString().trim();

        // 4. Appeler Flask (/analyze) pour obtenir le score (form-encoded)
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("cv_text", cvText);
        form.add("job_text", jobText);

       HttpEntity<MultiValueMap<String, String>> requestEntity =
        new HttpEntity<>(form, headers);

        ResponseEntity<Map> response =
        restTemplate.postForEntity(FLASK_URL, requestEntity, Map.class);

        Double score = 0.0;
        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Object rawScore = response.getBody().get("score");
            if (rawScore instanceof Number) {
                score = ((Number) rawScore).doubleValue();
            }
        }

        // 5. Créer l’objet Candidature en mémoire (pas encore sauvegardé)
        Candidature candidature = new Candidature();
        candidature.setPosteSouhaite(posteSouhaite);
        candidature.setNomComplet(nomComplet);
        candidature.setEmail(email);
        candidature.setTelephone(telephone);
        candidature.setLieuResidence(lieuResidence);
        candidature.setLettreMotivation(lettreMotivation);
        candidature.setCvFileName(cvFile.getOriginalFilename());
        candidature.setOffre(offre);
        candidature.setScore(score);

        // 6. Si score < seuil → REFUS, sinon → EN_ATTENTE + démarrage Camunda
        double seuil = 50.0;

        // CAS 1 : score < 50 → on refuse
        if (score < seuil) {
            // → journaux (log) pour comprendre ce qui se passe
            System.out.println("[Matching IA] Score obtenu (" + score + ") < seuil (" + seuil + "). Candidature REFUSEE.");
    
            // Appel du mail de refus
            try {
                mailService.sendRefusalEmail(email);
                System.out.println("[Matching IA] Mail de refus envoyé à : " + email);
            } catch (Exception e) {
                System.err.println("[Matching IA] ERREUR lors de l'envoi du mail de refus : " + e.getMessage());
                // On continue quand même, la sauvegarde en base se fera malgré l’erreur mail
            }
    
            // Enregistrement en base avec l'état REFUSEE
            candidature.setEtat(EtatCandidature.REFUSEE);
            return candidatureRepository.save(candidature);
        }


        // CAS 2 : score >= 50 → on garde en attente RH
        System.out.println("[Matching IA] Score obtenu (" + score + ") >= seuil (" + seuil + "). Démarrage de la pré-sélection RH.");
        candidature.setEtat(EtatCandidature.EN_ATTENTE);

        // 7. Sauvegarder en base pour obtenir un ID
        Candidature saved = candidatureRepository.save(candidature);

        // 8. Démarrer le process Camunda en injectant la variable “score”
        Map<String, Object> variables = new HashMap<>();
        variables.put("email", saved.getEmail());
        variables.put("poste", saved.getPosteSouhaite());
        variables.put("score", saved.getScore()); 
    
        // Vous utilisez un Message Start Event “startProcessMessage”
        ProcessInstance pi = runtimeService
                .startProcessInstanceByMessage("startProcessMessage", variables);
    
        // 9. Sauvegarder l’ID du process dans la candidature
        saved.setProcessInstanceId(pi.getProcessInstanceId());
        candidatureRepository.save(saved);
    
       //audit :
        auditService.log(
          saved.getId(),
          "CREATION_CANDIDATURE",
          "Nouvelle candidature créée pour le poste « " 
            + saved.getPosteSouhaite() + " »"
        );
        
        return saved;
    }



    @Override
    public Candidature getCandidatureById(Long id) {
        return candidatureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidature non trouvée avec l'ID : " + id));
    }


    @Override
    public Candidature updateEtat(Long id, EtatCandidature nouvelEtat) {
        Candidature cand = getCandidatureById(id);
        cand.setEtat(nouvelEtat);
        Candidature updated = candidatureRepository.save(cand);

        //audit
        auditService.log(
          id,
          "Décision managériale",
          "État passé à « " + nouvelEtat + " »"
        );

        return updated;
    }


    @Override
    public void deleteCandidature(Long id) {
        Candidature candidature = getCandidatureById(id);
        candidatureRepository.delete(candidature);
    }

    public void deleteAll() {
        entretienRepository.deleteAll();
        candidatureRepository.deleteAll();
    }
    
    @Override
    public Candidature saveCandidature(Candidature candidature) {
        return candidatureRepository.save(candidature);
    }
    
    @Override
    public List<Candidature> getAllCandidatures() {
        return candidatureRepository.findAll();
    }

    @Override
    public List<Candidature> getByEtat(EtatCandidature etat) {
        return candidatureRepository.findByEtat(etat);
    }

    @Override
    public List<Candidature> getCandidaturesValideesParManager() {
        return candidatureRepository.findByEtat(EtatCandidature.ACCEPTEE);
    }


    @Override
    public Candidature affecterAProjet(Long idCandidature, Projet projet) {
        Candidature candidature = getCandidatureById(idCandidature);
        candidature.setProjet(projet);
        return candidatureRepository.save(candidature);
    }



     
    // Affecter un candidat à un expert donné (seulement si l’expert a une demande ouverte + que le domaine/projet correspond)
    //Envoie un email au candidat pour le notifier.
    @Transactional
    public Candidature affecterExpert(Long candidatureId, Long expertId) {
        // 1. Charger la candidature
        Candidature cand = candidatureRepository.findById(candidatureId)
                .orElseThrow(() -> new RuntimeException("Candidature introuvable"));

        // 2. Charger l’utilisateur (expert) depuis la base
        User expert = userRepo.findById(expertId)
                .orElseThrow(() -> new RuntimeException("Expert introuvable"));

        // 3. Vérifier que l'utilisateur porte bien le rôle EXPERT_TECHNIQUE
        boolean isExpertTech = expert.getRoles().stream()
                .map(Role::getName)                    // on récupère le champ ERole
                .anyMatch(r -> r == ERole.EXPERT_TECHNIQUE);

        if (!isExpertTech) {
            throw new RuntimeException("Cet utilisateur n'est pas un expert technique");
        }

        // 4. Vérifier qu’il y a au moins une ExpertRequest ouverte pour le domaine de l’expert
        //    (On considère que 'domaineExpert' du User correspond au domaine dans ExpertRequest)
        String domaineExpert = expert.getDomaineExpert();
        if (domaineExpert == null || domaineExpert.isBlank()) {
            throw new RuntimeException("Le domaine de l'expert n'est pas renseigné");
        }


        // 6. Affecter l’expert à la candidature
        cand.setExpertAffecte(expert);
        Candidature updated = candidatureRepository.save(cand);

        // 7. Envoyer un e-mail de notification au candidat
        try {
            mailService.sendExpertAssignmentEmail(updated);
        } catch (Exception e) {
            // On logue l’erreur, mais on continue quand même : on a déjà sauvegardé l’affectation.
            System.err.println("Erreur lors de l'envoi de l'email d'affectation : " + e.getMessage());
        }

        return updated;
    }
    

    public Optional<Candidature> findByEmail(String email) {
    return candidatureRepository.findByEmail(email);
    }


}



