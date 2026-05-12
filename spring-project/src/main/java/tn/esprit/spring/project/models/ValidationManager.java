package tn.esprit.spring.project.models;

public class ValidationManager {
    private Long id;
    private Double noteManager;
    private String feedbackManager;
    private Boolean decisionManager; // true = accepté, false = refusé
  
    public ValidationManager() {
    }

    public ValidationManager(Long id, Double noteManager, String feedbackManager, Boolean decisionManager) {
        this.id = id;
        this.noteManager = noteManager;
        this.feedbackManager = feedbackManager;
        this.decisionManager = decisionManager;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getNoteManager() {
        return noteManager;
    }

    public void setNoteManager(Double noteManager) {
        this.noteManager = noteManager;
    }

    public String getFeedbackManager() {
        return feedbackManager;
    }

    public void setFeedbackManager(String feedbackManager) {
        this.feedbackManager = feedbackManager;
    }

    public Boolean getDecisionManager() {
        return decisionManager;
    }

    public void setDecisionManager(Boolean decisionManager) {
        this.decisionManager = decisionManager;
    }







    
}
