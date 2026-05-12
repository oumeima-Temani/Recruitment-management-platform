package tn.esprit.spring.project.models;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class EntretienTechnique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateEntretien;

    private String lienTest;

    @ManyToOne
    @JoinColumn(name = "candidature_id")
    private Candidature candidature;

    // Constructeurs
    public EntretienTechnique() {}

    public EntretienTechnique(LocalDateTime dateEntretien, String lienTest, Candidature candidature) {
        this.dateEntretien = dateEntretien;
        this.lienTest = lienTest;
        this.candidature = candidature;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getDateEntretien() { return dateEntretien; }
    public void setDateEntretien(LocalDateTime dateEntretien) { this.dateEntretien = dateEntretien; }

    public String getLienTest() { return lienTest; }
    public void setLienTest(String lienTest) { this.lienTest = lienTest; }

    public Candidature getCandidature() { return candidature; }
    public void setCandidature(Candidature candidature) { this.candidature = candidature; }
}
