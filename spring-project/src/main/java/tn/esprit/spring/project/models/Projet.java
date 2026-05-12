package tn.esprit.spring.project.models;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@Entity
public class Projet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String technologies;
    private String chefProjet;
    private LocalDate dateDebut;
    private String description;

    public Projet() {
    }
    
    public Projet(Long id, String titre, String technologies, String chefProjet, LocalDate dateDebut,
            String description) {
        this.id = id;
        this.titre = titre;
        this.technologies = technologies;
        this.chefProjet = chefProjet;
        this.dateDebut = dateDebut;
        this.description = description;
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTitre() {
        return titre;
    }
    public void setTitre(String titre) {
        this.titre = titre;
    }
    public String getTechnologies() {
        return technologies;
    }
    public void setTechnologies(String technologies) {
        this.technologies = technologies;
    }
    public String getChefProjet() {
        return chefProjet;
    }
    public void setChefProjet(String chefProjet) {
        this.chefProjet = chefProjet;
    }
    public LocalDate getDateDebut() {
        return dateDebut;
    }
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

}
    