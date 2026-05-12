package tn.esprit.spring.project.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import tn.esprit.spring.project.models.AuditLog;
import tn.esprit.spring.project.repository.AuditLogRepository;

//Enregistrer un log à chaque étape 

@Service
public class AuditService {

    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }

    public void log(Long candidatureId, String action, String details) {
        String user = SecurityContextHolder.getContext()
                          .getAuthentication()
                          .getName();
        AuditLog entry = new AuditLog();
        entry.setCandidatureId(candidatureId);
        entry.setUsername(user);
        entry.setAction(action);
        entry.setDetails(details);
        entry.setTimestamp(Instant.now());
        repo.save(entry);
    }
}