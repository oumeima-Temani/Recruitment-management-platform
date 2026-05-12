package tn.esprit.spring.project.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.ResultatTest;
import tn.esprit.spring.project.models.StatutEvaluation;
import tn.esprit.spring.project.models.TestTechnique;
import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.ResultatTestRepository;
import tn.esprit.spring.project.repository.TestTechniqueRepository;
import org.camunda.bpm.engine.RuntimeService;

@Service
public class ResultatTestService {

    @Autowired
    private ResultatTestRepository resultatRepo;

    @Autowired
    private CandidatureRepository candidatureRepo;

    @Autowired
    private TestTechniqueRepository testRepo;

    @Autowired
    private RuntimeService runtimeService;


    public ResultatTest enregistrerResultat(Long candidatureId, Long testId, int score, LocalDateTime dateTest) {
        Candidature c = candidatureRepo.findById(candidatureId).orElseThrow();
        TestTechnique test = testRepo.findById(testId).orElseThrow();
    
        ResultatTest res = new ResultatTest();
        res.setCandidature(c);
        res.setTest(test);
        res.setDateTest(dateTest);
        res.setScore(score);
    
        StatutEvaluation statut = score >= 60 ? StatutEvaluation.REUSSI : StatutEvaluation.ECHOUE;
        res.setStatut(statut);
    
        // Injecter dans le process Camunda si un processInstanceId existe
        if (c.getProcessInstanceId() != null) {
            String instanceId = c.getProcessInstanceId();
    
            runtimeService.setVariable(instanceId, "statutEvaluation", statut.name());
            runtimeService.setVariable(instanceId, "email", c.getEmail());
    
            System.out.println("✅ Variables Camunda injectées : statutEvaluation = " + statut.name() + ", email = " + c.getEmail());
        }
    
        return resultatRepo.save(res);
    }
    

    public List<ResultatTest> getAll() {
        return resultatRepo.findAll();
    }


    public ResultatTest getById(Long id) {
        return resultatRepo.findById(id).orElse(null);
    }
    

    public ResultatTest save(ResultatTest r) {
        ResultatTest saved = resultatRepo.save(r);

        Candidature c = r.getCandidature();
        if (c != null && c.getProcessInstanceId() != null) {
            runtimeService.setVariable(c.getProcessInstanceId(), "statutEvaluation", r.getStatut().name());
            runtimeService.setVariable(c.getProcessInstanceId(), "email", c.getEmail());

            System.out.println("✅ Mise à jour variables Camunda : statutEvaluation = " + r.getStatut().name());
        }

        return saved;
    }


}
