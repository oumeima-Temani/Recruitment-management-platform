package tn.esprit.spring.project.controllers;

import java.util.HashMap;
import java.util.Map;

import org.camunda.bpm.engine.HistoryService;
import org.camunda.bpm.engine.RuntimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tn.esprit.spring.project.repository.CandidatureRepository;
import tn.esprit.spring.project.repository.OffreEmploiRepository;
import tn.esprit.spring.project.repository.UserRepository;


@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    
    @Autowired
    private OffreEmploiRepository offreRepository;

    @Autowired
    private CandidatureRepository candidatureRepository;

    @Autowired
    private UserRepository userRepository;

    
    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private HistoryService historyService;

    @GetMapping("/offers")
    public long getTotalOffers() {
        return offreRepository.count();
    }

    @GetMapping("/candidatures")
    public long getTotalCandidatures() {
        return candidatureRepository.count();
    }

    @GetMapping("/users")
    public long getTotalUsers() {
        return userRepository.count();
    }

    //Suivi des processus de recrutement
    @GetMapping("/process-status")
    public Map<String, Long> getProcessStats() {
        Map<String, Long> stats = new HashMap<>();

        long activeCount = runtimeService.createProcessInstanceQuery().count();
        long finishedCount = historyService.createHistoricProcessInstanceQuery().finished().count();

        stats.put("actifs", activeCount);
        stats.put("termines", finishedCount);

        return stats;
    }
}