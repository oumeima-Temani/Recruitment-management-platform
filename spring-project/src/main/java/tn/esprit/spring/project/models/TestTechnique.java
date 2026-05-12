package tn.esprit.spring.project.models;

import jakarta.persistence.*;

@Entity
public class TestTechnique {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private String niveau;
    private int dureeMinutes;
    private String lienTest;


    public TestTechnique() {
    }


    public TestTechnique(Long id, String titre, String description, String niveau, int dureeMinutes, String lienTest) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.niveau = niveau;
        this.dureeMinutes = dureeMinutes;
        this.lienTest = lienTest;
    }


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


    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }


    public String getNiveau() {
        return niveau;
    }


    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }


    public int getDureeMinutes() {
        return dureeMinutes;
    }


    public void setDureeMinutes(int dureeMinutes) {
        this.dureeMinutes = dureeMinutes;
    }


    public String getLienTest() {
        return lienTest;
    }


    public void setLienTest(String lienTest) {
        this.lienTest = lienTest;
    }

    
    
 
}
