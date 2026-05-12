package tn.esprit.spring.project.camunda;

import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskHandler;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.esprit.spring.project.service.MailService;

@Component
public class NotifierCandidatWorker {

    @Autowired
    private MailService mailService;

    @EventListener(ApplicationReadyEvent.class)
    public void subscribeToTopic() {
        ExternalTaskClient client = ExternalTaskClient.create()
            .baseUrl("http://localhost:8080/engine-rest")
            .asyncResponseTimeout(10000) // 10 secondes
            .build();

        client.subscribe("notifierRefus")
            .lockDuration(1000)
            .handler(new ExternalTaskHandler() {
                @Override
                public void execute(ExternalTask task, ExternalTaskService taskService) {
                    try {
                        String email = task.getVariable("email");
                        System.out.println("[Worker] Envoi de mail de refus à : " + email);

                        mailService.sendRefusalEmail(email); 

                        taskService.complete(task);
                        System.out.println("[Worker] Email de refus envoyé avec succès.");

                    } catch (Exception e) {
                        System.err.println("[Worker] Erreur lors de l'envoi de l'email de refus : " + e.getMessage());
                        taskService.handleFailure(task, "Erreur mail", e.getMessage(), 0, 1000);
                    }
                }
            })
            .open();

        client.subscribe("notifierAccept")
        .lockDuration(1000)
        .handler(new ExternalTaskHandler() {
            @Override
            public void execute(ExternalTask task, ExternalTaskService taskService) {
                try {
                    String email = task.getVariable("email");
                    System.out.println("[Worker] Envoi de mail d'acceptation à : " + email);
    
                    mailService.sendAcceptanceEmail(email);
    
                    taskService.complete(task);
                    System.out.println("[Worker] Email d'acceptation envoyé avec succès.");
    
                } catch (Exception e) {
                    System.err.println("[Worker] Erreur lors de l'envoi de l'email d'acceptation : " + e.getMessage());
                    taskService.handleFailure(task, "Erreur mail", e.getMessage(), 0, 1000);
                }
            }
        })
        .open();
    
        System.out.println("Workers Camunda démarrés : notifierRefus & notifierAccept");
    }
}
