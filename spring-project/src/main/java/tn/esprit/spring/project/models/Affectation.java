package tn.esprit.spring.project.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Affectation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Candidature candidature;

    @ManyToOne
    private DemandeExpert demande;

    @Column(nullable = false)
    private LocalDateTime dateAffectation = LocalDateTime.now();

    public Affectation(Long id, Candidature candidature, DemandeExpert demande, LocalDateTime dateAffectation) {
        this.id = id;
        this.candidature = candidature;
        this.demande = demande;
        this.dateAffectation = dateAffectation;
    }


    public Affectation() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Candidature getCandidature() {
        return candidature;
    }

    public void setCandidature(Candidature candidature) {
        this.candidature = candidature;
    }

    public DemandeExpert getDemande() {
        return demande;
    }

    public void setDemande(DemandeExpert demande) {
        this.demande = demande;
    }

    public LocalDateTime getDateAffectation() {
        return dateAffectation;
    }

    public void setDateAffectation(LocalDateTime dateAffectation) {
        this.dateAffectation = dateAffectation;
    }

    

    
}
