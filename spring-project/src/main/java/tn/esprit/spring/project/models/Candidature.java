package tn.esprit.spring.project.models;


import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;


@Entity
public class Candidature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    

    private String posteSouhaite;
    private String nomComplet;
    private String email;
    private String telephone;
    private String lieuResidence;

    @Column(length = 500)
    private String lettreMotivation;

    private String cvFileName; 

    @Column(name = "process_instance_id")
    private String processInstanceId;

 
    @Enumerated(EnumType.STRING)
    private EtatCandidature etat;


    @ManyToOne
    private OffreEmploi offreEmploi;


    private boolean propositionEnvoyee; // par défaut false
    private Boolean propositionAcceptee; // null: pas encore répondu, true: accepté, false: refusée


    public void mettreAJourEtat(EtatCandidature nouvelEtat) {
        this.etat = nouvelEtat;
    }

    //relation vers OffreEmploi
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "offre_id")
    private OffreEmploi offre;

    //relation vers Resultat des tests
    @OneToMany(mappedBy = "candidature", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnoreProperties("candidature") //pour éviter la récursion infinie
    private List<ResultatTest> resultats;
    
    //validation de manager
    private Double noteManager;
    private String feedbackManager;
    private Boolean decisionManager;

    @CreationTimestamp
    private LocalDateTime createdAt;

    
    //relation avec les projets ( affectaion )
    @ManyToOne
    @JoinColumn(name = "projet_id")
    private Projet projet;
    
    //scoreMatching de la candidature
    @Column(nullable = true)
    private Double score;    


    // Champ "expert affecté" par l Rh 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id")
    private User expertAffecte;

    @ManyToOne
    @JoinColumn(name = "demande_id")
    private DemandeExpert demandeExpert;


    // Getters, setters, constructeurs
    public Candidature() {}

    
    public Candidature(Long id, String posteSouhaite, String nomComplet, String email, String telephone,
            String lieuResidence, String lettreMotivation, String cvFileName) {
        this.id = id;
        this.posteSouhaite = posteSouhaite;
        this.nomComplet = nomComplet;
        this.email = email;
        this.telephone = telephone;
        this.lieuResidence = lieuResidence;
        this.lettreMotivation = lettreMotivation;
        this.cvFileName = cvFileName;
    }


    public Candidature(Long id, String posteSouhaite, String nomComplet, String email, String telephone,
            String lieuResidence, String lettreMotivation, String cvFileName, String processInstanceId,
            EtatCandidature etat, OffreEmploi offreEmploi, OffreEmploi offre, List<ResultatTest> resultats,
            Double noteManager, String feedbackManager, Boolean decisionManager) {
        this.id = id;
        this.posteSouhaite = posteSouhaite;
        this.nomComplet = nomComplet;
        this.email = email;
        this.telephone = telephone;
        this.lieuResidence = lieuResidence;
        this.lettreMotivation = lettreMotivation;
        this.cvFileName = cvFileName;
        this.processInstanceId = processInstanceId;
        this.etat = etat;
        this.offreEmploi = offreEmploi;
        this.offre = offre;
        this.resultats = resultats;
        this.noteManager = noteManager;
        this.feedbackManager = feedbackManager;
        this.decisionManager = decisionManager;
    }

 

    public Candidature(Long id, String posteSouhaite, String nomComplet, String email, String telephone,
            String lieuResidence, String lettreMotivation, String cvFileName, String processInstanceId,
            EtatCandidature etat, OffreEmploi offreEmploi, OffreEmploi offre, List<ResultatTest> resultats,
            Double noteManager, String feedbackManager, Boolean decisionManager, Projet projet, Double score) {
        this.id = id;
        this.posteSouhaite = posteSouhaite;
        this.nomComplet = nomComplet;
        this.email = email;
        this.telephone = telephone;
        this.lieuResidence = lieuResidence;
        this.lettreMotivation = lettreMotivation;
        this.cvFileName = cvFileName;
        this.processInstanceId = processInstanceId;
        this.etat = etat;
        this.offreEmploi = offreEmploi;
        this.offre = offre;
        this.resultats = resultats;
        this.noteManager = noteManager;
        this.feedbackManager = feedbackManager;
        this.decisionManager = decisionManager;
        this.projet = projet;
        this.score = score;
    }



    public Candidature(Long id, String posteSouhaite, String nomComplet, String email, String telephone,
            String lieuResidence, String lettreMotivation, String cvFileName, String processInstanceId,
            EtatCandidature etat, OffreEmploi offreEmploi, boolean propositionEnvoyee, Boolean propositionAcceptee,
            OffreEmploi offre, List<ResultatTest> resultats, Double noteManager, String feedbackManager,
            Boolean decisionManager, Projet projet, Double score) {
        this.id = id;
        this.posteSouhaite = posteSouhaite;
        this.nomComplet = nomComplet;
        this.email = email;
        this.telephone = telephone;
        this.lieuResidence = lieuResidence;
        this.lettreMotivation = lettreMotivation;
        this.cvFileName = cvFileName;
        this.processInstanceId = processInstanceId;
        this.etat = etat;
        this.offreEmploi = offreEmploi;
        this.propositionEnvoyee = propositionEnvoyee;
        this.propositionAcceptee = propositionAcceptee;
        this.offre = offre;
        this.resultats = resultats;
        this.noteManager = noteManager;
        this.feedbackManager = feedbackManager;
        this.decisionManager = decisionManager;
        this.projet = projet;
        this.score = score;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPosteSouhaite() {
        return posteSouhaite;
    }

    public void setPosteSouhaite(String posteSouhaite) {
        this.posteSouhaite = posteSouhaite;
    }

    public String getNomComplet() {
        return nomComplet;
    }

    public void setNomComplet(String nomComplet) {
        this.nomComplet = nomComplet;
    }

    
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getLieuResidence() {
        return lieuResidence;
    }

    public void setLieuResidence(String lieuResidence) {
        this.lieuResidence = lieuResidence;
    }

    public String getLettreMotivation() {
        return lettreMotivation;
    }

    public void setLettreMotivation(String lettreMotivation) {
        this.lettreMotivation = lettreMotivation;
    }

    public String getCvFileName() {
        return cvFileName;
    }

    public void setCvFileName(String cvFileName) {
        this.cvFileName = cvFileName;
    }


    public EtatCandidature getEtat() {
        return etat;
    }


    public void setEtat(EtatCandidature etat) {
        this.etat = etat;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }
    
    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }

    public OffreEmploi getOffre() {
        return offre;
    }
    
    public void setOffre(OffreEmploi offre) {
        this.offre = offre;
    }


    public OffreEmploi getOffreEmploi() {
        return offreEmploi;
    }


    public void setOffreEmploi(OffreEmploi offreEmploi) {
        this.offreEmploi = offreEmploi;
    }


    public List<ResultatTest> getResultats() {
        return resultats;
    }


    public void setResultats(List<ResultatTest> resultats) {
        this.resultats = resultats;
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
    
    public Projet getProjet() {
        return projet;
    }
    
    public void setProjet(Projet projet) {
        this.projet = projet;
    }


    public Double getScore() {
        return score;
    }


    public void setScore(Double score) {
        this.score = score;
    }


    public boolean isPropositionEnvoyee() {
        return propositionEnvoyee;
    }


    public void setPropositionEnvoyee(boolean propositionEnvoyee) {
        this.propositionEnvoyee = propositionEnvoyee;
    }


    public Boolean getPropositionAcceptee() {
        return propositionAcceptee;
    }


    public void setPropositionAcceptee(Boolean propositionAcceptee) {
        this.propositionAcceptee = propositionAcceptee;
    }


    public User getExpertAffecte() {
        return expertAffecte;
    }


    public void setExpertAffecte(User expertAffecte) {
        this.expertAffecte = expertAffecte;
    }

    public void setDemandeExpert(DemandeExpert d) { this.demandeExpert = d; }
    
    public DemandeExpert getDemandeExpert() { return demandeExpert; }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    


    
}
