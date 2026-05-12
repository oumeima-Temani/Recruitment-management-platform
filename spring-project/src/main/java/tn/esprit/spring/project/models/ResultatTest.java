package tn.esprit.spring.project.models;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class ResultatTest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidature_id")
    @JsonIgnoreProperties("resultats") // empêche la boucle infinie lors du JSON
    private Candidature candidature;


    @ManyToOne
    private TestTechnique test;

    private LocalDateTime dateTest;
    private int score;

    @Enumerated(EnumType.STRING)
    private StatutEvaluation statut; // reussi, echoue


    public ResultatTest() {
    }

    public ResultatTest(Long id, Candidature candidature, TestTechnique test, LocalDateTime dateTest, int score,
            StatutEvaluation statut) {
        this.id = id;
        this.candidature = candidature;
        this.test = test;
        this.dateTest = dateTest;
        this.score = score;
        this.statut = statut;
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

    public TestTechnique getTest() {
        return test;
    }

    public void setTest(TestTechnique test) {
        this.test = test;
    }

    public LocalDateTime getDateTest() {
        return dateTest;
    }

    public void setDateTest(LocalDateTime dateTest) {
        this.dateTest = dateTest;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public StatutEvaluation getStatut() {
        return statut;
    }

    public void setStatut(StatutEvaluation statut) {
        this.statut = statut;
    }


    
}
