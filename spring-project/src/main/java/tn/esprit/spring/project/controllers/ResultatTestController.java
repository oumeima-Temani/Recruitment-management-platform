package tn.esprit.spring.project.controllers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.camunda.bpm.engine.RuntimeService;
import org.camunda.bpm.engine.TaskService;
import org.camunda.bpm.engine.task.Task;

import tn.esprit.spring.project.models.ResultatTest;
import tn.esprit.spring.project.models.StatutEvaluation;
import tn.esprit.spring.project.service.ResultatTestService;

@RestController
@RequestMapping("/api/resultats")
@CrossOrigin
public class ResultatTestController {

    @Autowired
    private ResultatTestService resultatService;

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;




    @PostMapping("/ajouter")
    public ResponseEntity<ResultatTest> ajouterResultat(@RequestBody Map<String, String> body) {
        Long candidatureId = Long.parseLong(body.get("candidatureId"));
        Long testId = Long.parseLong(body.get("testId"));
        int score = Integer.parseInt(body.get("score"));
        LocalDateTime dateTest = LocalDateTime.parse(body.get("dateTest"));
    
        // Enregistrer le résultat
        ResultatTest res = resultatService.enregistrerResultat(candidatureId, testId, score, dateTest);
    
        // Déterminer le statut
        String statutEvaluation = (score >= 60) ? "REUSSI" : "ECHOUE";
        res.setStatut(StatutEvaluation.valueOf(statutEvaluation));
        resultatService.save(res);
    
        // Récupérer l’instance du process Camunda
        String processInstanceId = res.getCandidature().getProcessInstanceId(); 
    
        // Chercher la tâche "Évaluation technique" liée à ce process
        Task task = taskService.createTaskQuery()
        .processInstanceId(processInstanceId)
        .taskDefinitionKey("Activity_1ax3t0j") // id mt3 etape "evaluation technique" f camunda
        .singleResult();
    
        if (task != null) {
            Map<String, Object> variables = Map.of("statutEvaluation", statutEvaluation);

           // Afficher l'ID de la tâche et le statut calculé
            System.out.println("[DEBUG] Task ID: " + task.getId());
            System.out.println("[DEBUG] statutEvaluation = " + statutEvaluation);

            // Terminer la tâche Camunda
            taskService.complete(task.getId(), variables);
            System.out.println("[Camunda] Tâche 'Évaluation technique' complétée avec statut = " + statutEvaluation);
        } else {
            System.err.println("[Camunda] Tâche non trouvée pour processInstanceId = " + processInstanceId);
        }
    
        return ResponseEntity.ok(res);
    }
    

    @GetMapping
    public List<ResultatTest> getAllResultats() {
        return resultatService.getAll();
    }

    @PutMapping("/update")
    public ResponseEntity<ResultatTest> updateResultat(@RequestBody ResultatTest resultat) {
        ResultatTest existing = resultatService.getById(resultat.getId());
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setScore(resultat.getScore());
        existing.setStatut(resultat.getScore() >= 60 ? StatutEvaluation.REUSSI : StatutEvaluation.ECHOUE);
        existing.setDateTest(resultat.getDateTest());

        ResultatTest updated = resultatService.save(existing);
        return ResponseEntity.ok(updated);
    }


}
