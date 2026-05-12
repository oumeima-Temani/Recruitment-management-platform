package tn.esprit.spring.project.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import org.camunda.bpm.engine.TaskService;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.runtime.ProcessInstance;
import org.camunda.bpm.engine.task.Task;

import tn.esprit.spring.project.models.AuditLog;
import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.EtatCandidature;
import tn.esprit.spring.project.models.OffreEmploi;
import tn.esprit.spring.project.models.Projet;
import tn.esprit.spring.project.models.Proposition;
import tn.esprit.spring.project.models.ResultatTest;
import tn.esprit.spring.project.models.StatutEvaluation;
import tn.esprit.spring.project.models.ValidationManager;
import tn.esprit.spring.project.repository.AuditLogRepository;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.OffreEmploiRepository;
import tn.esprit.spring.project.repository.ResultatTestRepository;
import tn.esprit.spring.project.service.CandidatureService;
import tn.esprit.spring.project.service.MailService;
import tn.esprit.spring.project.service.ProjetService;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Collectors;



@RestController
@RequestMapping("/api/candidatures")
@CrossOrigin(origins = "*")
public class CandidatureController {

    @Autowired
    private CandidatureService candidatureService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;


    @Autowired
    private ResultatTestRepository  resultatTestRepository ;  

    @Autowired
    private OffreEmploiRepository offreEmploiRepository;

    @Autowired
    private CandidatureRepository candidatureRepository;

    @Autowired
    private MailService mailService; 

    @Autowired
    private ProjetService projetService; 

    @Autowired 
    private AuditLogRepository auditRepo;


   // private final String UPLOAD_DIR = "uploads/cv/";
   private final RestTemplate restTemplate = new RestTemplate();


    /**
     * cette Endpoint :
     *   Reçoit en multipart/form-data :
     *     - posteSouhaite, nomComplet, email, telephone, lieuResidence,
     *       lettreMotivation, cv (MultipartFile)
     *  Délègue à CandidatureService.createCandidatureWithMatching pour :
     *     1. extraire le texte du PDF
     *     2. construire dynamiquement le jobText depuis l’offre en base
     *     3. appeler Flask (/analyze) pour récupérer le score
     *     4. sauvegarder la candidature avec score et état initial
     */
    @PostMapping("/submit")
    public ResponseEntity<?> handleCandidature(
            @RequestParam("posteSouhaite")    String posteSouhaite,
            @RequestParam("nomComplet")       String nomComplet,
            @RequestParam("email")            String email,
            @RequestParam("telephone")        String telephone,
            @RequestParam("lieuResidence")    String lieuResidence,
            @RequestParam("lettreMotivation") String lettreMotivation,
            @RequestParam("cv")               MultipartFile cvFile
    ) {
        try {
            System.out.println("[Soumission] Nouvelle candidature reçue de : "
                + nomComplet + " pour le poste : " + posteSouhaite);
    
            // 1. Extraction du texte PDF (Apache PDFBox)
            PDDocument document = PDDocument.load(cvFile.getInputStream());
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String cvText = pdfStripper.getText(document);
            document.close();
    
            // 2. Sauvegarde du fichier sur disque
            String uploadPath = System.getProperty("user.dir") + "/uploads/cv/";
            String fileName = System.currentTimeMillis() + "_" + cvFile.getOriginalFilename();
            File dest = new File(uploadPath + fileName);
            dest.getParentFile().mkdirs();
            cvFile.transferTo(dest);
    
            // 3. Construction de l’objet Candidature (en mémoire, avant Camunda/DB)
            Candidature candidature = new Candidature();
            candidature.setPosteSouhaite(posteSouhaite);
            candidature.setNomComplet(nomComplet);
            candidature.setEmail(email);
            candidature.setTelephone(telephone);
            candidature.setLieuResidence(lieuResidence);
            candidature.setLettreMotivation(lettreMotivation);
            candidature.setCvFileName(fileName);
    
            // 4. Sauvegarde initiale en base pour obtenir un ID
            Candidature savedCandidature = candidatureService.saveCandidature(candidature);
    
            // 5. Appel à Flask pour récupérer le score IA
            //    → Flask attend un JSON { "candidatureId":…, "offreId":…, "cvFilePath": "…" }
            OffreEmploi offre = offreEmploiRepository.findByTitrePoste(posteSouhaite);
            Long offreId = (offre != null ? offre.getId() : 0L);
            String cheminAbsoluDuPdf = dest.getAbsolutePath();
    
            // Construire le payload JSON
            Map<String,Object> payload = new HashMap<>();
            payload.put("candidatureId", savedCandidature.getId());
            payload.put("offreId",       offreId);
            payload.put("cvFilePath",    cheminAbsoluDuPdf);
    
            // Préparer les headers pour JSON
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
    
            // Envoyer le JSON à Flask
            HttpEntity<Map<String,Object>> requestEntity = new HttpEntity<>(payload, headers);
            ResponseEntity<Map> responseFlask = restTemplate
                .postForEntity("http://127.0.0.1:5051/analyze", requestEntity, Map.class);
    
            // Récupérer le score renvoyé par Flask
            double score = 0.0;
            if (responseFlask.getStatusCode() == HttpStatus.OK && responseFlask.getBody() != null) {
                Object rawScore = responseFlask.getBody().get("score");
                if (rawScore instanceof Number) {
                    score = ((Number) rawScore).doubleValue();
                }
            }
            savedCandidature.setScore(score);
    
            // 6. Décision en fonction du score (seuil 50 %)
            double seuil = 50.0;
            if (score < seuil) {
                // ---- CAS REFUS ----
                System.out.println("[Matching IA] Score (" + score + ") < seuil (" + seuil + ") → REFUS.");
                // Envoi du mail de refus (silencieusement si erreur)
                try {
                    mailService.sendRefusalEmail(email);
                } catch (Exception e) {
                    System.err.println("[Matching IA] Erreur envoi mail refus : " + e.getMessage());
                }
                savedCandidature.setEtat(EtatCandidature.REFUSEE);
                candidatureService.saveCandidature(savedCandidature);
    
                Map<String,Object> result = new HashMap<>();
                result.put("message", "Candidature REFUSEE (score trop faible)");
                result.put("score", score);
                result.put("candidatureId", savedCandidature.getId());
                return ResponseEntity.ok(result);
    
            } else {
                // ---- CAS ACCEPTÉ (EN_ATTENTE) ----
                System.out.println("[Matching IA] Score (" + score + ") >= seuil (" + seuil + ") → EN_ATTENTE RH.");
                savedCandidature.setEtat(EtatCandidature.EN_ATTENTE);
                candidatureService.saveCandidature(savedCandidature);
    
                // Démarrer le process Camunda en injectant la variable "score"
                Map<String,Object> vars = new HashMap<>();
                vars.put("destinationId", savedCandidature.getId());
                vars.put("email",         savedCandidature.getEmail());
                vars.put("profil",        savedCandidature.getPosteSouhaite());
                vars.put("score",         savedCandidature.getScore());
    
                ProcessInstance instance = runtimeService
                        .startProcessInstanceByMessage("startProcessMessage", vars);
                savedCandidature.setProcessInstanceId(instance.getProcessInstanceId());
                candidatureService.saveCandidature(savedCandidature);
    
                Map<String,Object> result = new HashMap<>();
                result.put("message",       "Candidature en attente RH (process démarré)");
                result.put("score",         score);
                result.put("candidatureId", savedCandidature.getId());
                result.put("processId",     instance.getProcessInstanceId());
                return ResponseEntity.ok(result);
            }
    
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body("Erreur lors de l'envoi : " + e.getMessage());
        }
    }
    



    // Liste de toutes les candidatures
    @GetMapping("/AllCandidatures")
    public ResponseEntity<List<Candidature>> getAllCandidatures() {
        return ResponseEntity.ok(candidatureService.getAllCandidatures());
    }

    // Récupérer une candidature par ID
    @GetMapping("/{id}")
    public ResponseEntity<Candidature> getCandidatureById(@PathVariable Long id) {
        return ResponseEntity.ok(candidatureService.getCandidatureById(id));
    }

    // Mise à jour de l'état d'une candidature
    @PutMapping("/{id}/updateEtat")
    public ResponseEntity<Candidature> updateEtat(@PathVariable Long id, @RequestParam EtatCandidature nouvelEtat) {
        return ResponseEntity.ok(candidatureService.updateEtat(id, nouvelEtat));
    }


    @GetMapping("/cv/{filename:.+}")
    public ResponseEntity<Resource> downloadCV(@PathVariable String filename) {
        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/cv/";
            java.nio.file.Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists()) {
                return ResponseEntity.ok()
                        .header("Content-Disposition", "attachment; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    @PostMapping("/preselection")
    public ResponseEntity<String> traiterPreselection(@RequestBody Map<String, String> payload) {
        try {
            Long candidatureId = Long.parseLong(payload.get("candidatureId"));
            String decision = payload.get("decision");
    
            System.out.println("Décision reçue pour la candidature " + candidatureId + " : " + decision);
    
            EtatCandidature etat;
            try {
                etat = EtatCandidature.valueOf(decision.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Décision invalide !");
            }
    
            // Met à jour l'état dans la base
            candidatureService.updateEtat(candidatureId, etat);
    
            Candidature candidature = candidatureService.getCandidatureById(candidatureId); 
    
            // Recherche la tâche en attente côté RH
            Task task = taskService.createTaskQuery()
                    .taskName("Pré-sélection par RH")
                    .processVariableValueEquals("destinationId", candidatureId)
                    .singleResult();
    
            Map<String, Object> variables = new HashMap<>();
            variables.put("decision", etat.name());
            variables.put("email", candidature.getEmail());
    
            if (task != null) {
                String processInstanceId = task.getProcessInstanceId();
                System.out.println("Tâche RH trouvée pour la candidature ID " + candidatureId);
    
                taskService.complete(task.getId(), variables);
                System.out.println("Tâche RH complétée avec décision + email injecté.");
            } else {
                // Si la tâche RH est déjà terminée
                List<ProcessInstance> processInstances = runtimeService.createProcessInstanceQuery()
                        .variableValueEquals("destinationId", candidatureId)
                        .list();
    
                for (ProcessInstance instance : processInstances) {
                    runtimeService.setVariable(instance.getId(), "decision", etat.name());
                    runtimeService.setVariable(instance.getId(), "email", candidature.getEmail()); 

                    System.out.println("Variable 'decision' injectée manuellement dans le process : " + instance.getId());
                }
            }
    

            return ResponseEntity.ok("Pré-sélection enregistrée avec succès !");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erreur lors du traitement : " + e.getMessage());
        }
    }
    
    
    @GetMapping("/mes-affectations")
    public List<Candidature> getMesAffectations(@RequestParam Long expertId) {
    return candidatureRepository.findByExpertAffecte_Id(expertId);

    }


    
    // Suppression d'une candidature
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCandidature(@PathVariable Long id) {
        candidatureService.deleteCandidature(id);
        return ResponseEntity.ok("Candidature supprimée avec succès !");
    }

    @DeleteMapping("/deleteAll")
    public ResponseEntity<String> deleteAllCandidatures() {
        candidatureService.deleteAll();
        return ResponseEntity.ok("Toutes les candidatures ont été supprimées !");
    }


   //liste des candidatures acceptées par RH 
    @GetMapping("/preselectionnees")
    public List<Candidature> getPreselectionnees() {
        return candidatureService.getByEtat(EtatCandidature.ACCEPTEE);
    }

    //liste des candidatures acceptées par RH + expert technique
    @GetMapping("/validesParExpert")
    public List<Candidature> getCandidaturesValideesParExpert() {
        return candidatureService.getByEtat(EtatCandidature.ACCEPTEE)
            .stream()
            .filter(c -> {
                List<ResultatTest> tests = resultatTestRepository.findAllByCandidature(c);
                return tests.stream().anyMatch(r -> r.getStatut() == StatutEvaluation.REUSSI);
            })
            .collect(Collectors.toList());
    }
    

    //Validation par le manager 
    @PostMapping("/validationManager")
    public ResponseEntity<String> validerParManager(@RequestBody ValidationManager payload) {
        try {
            Long candidatureId = payload.getId();
            Candidature candidature = candidatureService.getCandidatureById(candidatureId);
    
            // Mettre à jour les champs
            candidature.setNoteManager(payload.getNoteManager());
            candidature.setFeedbackManager(payload.getFeedbackManager());
            candidature.setDecisionManager(payload.getDecisionManager());
            candidatureService.saveCandidature(candidature);
    
            // Envoyer le mail RH + candidat
            mailService.envoyerFeedbackRH(candidature);
    
            // Compléter la tâche Camunda
            Task task = taskService.createTaskQuery()
                .taskName("Validation managériale")
                .processVariableValueEquals("destinationId", candidatureId)
                .singleResult();
    
            if (task != null) {
                Map<String, Object> vars = new HashMap<>();
                vars.put("decisionManager", payload.getDecisionManager());
                vars.put("email", candidature.getEmail());
    
                taskService.complete(task.getId(), vars);
                System.out.println("[Camunda] Tâche 'Validation managériale' complétée.");
            }
    
            return ResponseEntity.ok("Validation managériale enregistrée avec succès.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur : " + e.getMessage());
        }
    }
    
    
    // Liste des candidatures validées par le manager
    @GetMapping("/validees-par-manager")
    public List<Candidature> getCandidaturesValideesParManager() {
        return candidatureService.getCandidaturesValideesParManager();
    }

    // Affecter une candidature à un projet
    @PutMapping("/{idCandidature}/affecter-projet/{idProjet}")
    public ResponseEntity<Candidature> affecterCandidatureAProjet(@PathVariable Long idCandidature, @PathVariable Long idProjet) {
        Optional<Projet> projetOpt = projetService.getProjetById(idProjet);
        if (projetOpt.isPresent()) {
            Candidature updated = candidatureService.affecterAProjet(idCandidature, projetOpt.get());
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/preselectionnees/non-affectees")
    public ResponseEntity<List<Candidature>> getNonAffectees() {
    List<Candidature> list = candidatureRepository
        .findAcceptedAndUnassigned(EtatCandidature.ACCEPTEE);
    return ResponseEntity.ok(list);
    }


  //stat ( dashboard )
  @GetMapping("/candidatures-stats")
  public Map<String, Long> getCandidatureStats() {
      Map<String, Long> stats = new HashMap<>();
      stats.put("total", candidatureRepository.count());
      stats.put("accepted", (long) candidatureRepository.findByEtat(EtatCandidature.ACCEPTEE).size());
      stats.put("rejected", (long) candidatureRepository.findByEtat(EtatCandidature.REFUSEE).size());
      return stats;
  }
  
  // Récupérer la proposition pour un candidat
    @GetMapping("/proposition/{email}")
    public ResponseEntity<Proposition> getProposition(@PathVariable String email) {
    Optional<Candidature> opt = candidatureService.findByEmail(email)
        .filter(c -> Boolean.TRUE.equals(c.getDecisionManager()));
    if (opt.isEmpty()) {
        return ResponseEntity.noContent().build();
    }
    Candidature cand = opt.get();
    // imaginons que vous ayez une méthode pour récupérer l’offre liée
    OffreEmploi offre = offreEmploiRepository.findByTitrePoste(cand.getPosteSouhaite());
    Proposition dto = new Proposition(cand, offre);
    return ResponseEntity.ok(dto);
    }

        

    @PutMapping("/{idCandidature}/assign-expert")
    public ResponseEntity<?> assignerExpert(
            @PathVariable Long idCandidature,
            @RequestBody Map<String, Long> payload
    ) {
        try {
            Long expertId = payload.get("expertId");
            Candidature updated = candidatureService.affecterExpert(idCandidature, expertId);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException ex) {
            // retourner une erreur paramétrée si l’expert n’a pas fait de demande ou que le domaine ne correspond pas
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }



    @GetMapping("/history/{candidatureId}")
    public List<AuditLog> getHistory(@PathVariable Long candidatureId) {
        return auditRepo.findByCandidatureIdOrderByTimestampDesc(candidatureId);
    }

}
