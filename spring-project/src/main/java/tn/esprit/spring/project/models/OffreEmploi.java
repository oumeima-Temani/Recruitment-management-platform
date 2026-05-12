package tn.esprit.spring.project.models;

import jakarta.persistence.*;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@Entity
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class OffreEmploi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titrePoste;
    private String nomEntreprise;

    @Enumerated(EnumType.STRING)
    private TypeContrat typeContrat;

    private String pays;
    private String ville;
    private String nombreCandidats;
    private String nombrePostes;
    private String salaire;
    private String duree; 
    private String tauxHoraire; 


    @Column(name = "description_courte")
    private String descriptionCourte;

    @Column(name = "description_longue")
    private String descriptionLongue;

    @Column(name = "date_publication", nullable = false)
    private String datePub;

    @Column(name = "date_expiration", nullable = false)
    private String dateExpiration;

    private String image;

    @Column(nullable = true)
    private Boolean badge;

    @ElementCollection
    @CollectionTable(name = "offre_emploi_competences", joinColumns = @JoinColumn(name = "offre_emploi_id"))
    @Column(name = "competences")
    @org.hibernate.annotations.Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
    private List<String> competences;
    

    @Column(name = "test_url")
    private String lienTest; 


    // Constructeur
    public OffreEmploi() {
    }

    public OffreEmploi(Long id, String titrePoste, String nomEntreprise, TypeContrat typeContrat, String pays,
            String ville, String nombreCandidats, String nombrePostes, String salaire, String duree, String tauxHoraire,
            String descriptionCourte, String descriptionLongue, String datePub, String dateExpiration, String image,
            Boolean badge, List<String> competences) {
        this.id = id;
        this.titrePoste = titrePoste;
        this.nomEntreprise = nomEntreprise;
        this.typeContrat = typeContrat;
        this.pays = pays;
        this.ville = ville;
        this.nombreCandidats = nombreCandidats;
        this.nombrePostes = nombrePostes;
        this.salaire = salaire;
        this.duree = duree;
        this.tauxHoraire = tauxHoraire;
        this.descriptionCourte = descriptionCourte;
        this.descriptionLongue = descriptionLongue;
        this.datePub = datePub;
        this.dateExpiration = dateExpiration;
        this.image = image;
        this.badge = badge;
        this.competences = competences;
    }




    public OffreEmploi(Long id, String titrePoste, String nomEntreprise, TypeContrat typeContrat, String pays,
            String ville, String nombreCandidats, String nombrePostes, String salaire, String duree, String tauxHoraire,
            String descriptionCourte, String descriptionLongue, String datePub, String dateExpiration, String image,
            Boolean badge, List<String> competences, String lienTest) {
        this.id = id;
        this.titrePoste = titrePoste;
        this.nomEntreprise = nomEntreprise;
        this.typeContrat = typeContrat;
        this.pays = pays;
        this.ville = ville;
        this.nombreCandidats = nombreCandidats;
        this.nombrePostes = nombrePostes;
        this.salaire = salaire;
        this.duree = duree;
        this.tauxHoraire = tauxHoraire;
        this.descriptionCourte = descriptionCourte;
        this.descriptionLongue = descriptionLongue;
        this.datePub = datePub;
        this.dateExpiration = dateExpiration;
        this.image = image;
        this.badge = badge;
        this.competences = competences;
        this.lienTest = lienTest;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitrePoste() { return titrePoste; }
    public void setTitrePoste(String titrePoste) { this.titrePoste = titrePoste; }

    public String getNomEntreprise() { return nomEntreprise; }
    public void setNomEntreprise(String nomEntreprise) { this.nomEntreprise = nomEntreprise; }

    public TypeContrat getTypeContrat() { return typeContrat; }
    public void setTypeContrat(TypeContrat typeContrat) { this.typeContrat = typeContrat; }

    public String getPays() { return pays; }
    public void setPays(String pays) { this.pays = pays; }

    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }

    public String getNombreCandidats() { return nombreCandidats; }
    public void setNombreCandidats(String nombreCandidats) { this.nombreCandidats = nombreCandidats; }

    public String getNombrePostes() { return nombrePostes; }
    public void setNombrePostes(String nombrePostes) { this.nombrePostes = nombrePostes; }

    public String getSalaire() { return salaire; }
    public void setSalaire(String salaire) { this.salaire = salaire; }

    public String getDescriptionCourte() { return descriptionCourte; }
    public void setDescriptionCourte(String descriptionCourte) { this.descriptionCourte = descriptionCourte; }

    public String getDescriptionLongue() { return descriptionLongue; }
    public void setDescriptionLongue(String descriptionLongue) { this.descriptionLongue = descriptionLongue; }

    public String getDatePub() { return datePub; }
    public void setDatePub(String datePub) { this.datePub = datePub; }

    public String getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(String dateExpiration) { this.dateExpiration = dateExpiration; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Boolean getBadge() { return badge; }
    public void setBadge(Boolean badge) { this.badge = badge; }


    public String getDuree() {
        return duree;
    }

    public void setDuree(String duree) {
        this.duree = duree;
    }

    public String getTauxHoraire() {
        return tauxHoraire;
    }

    public void setTauxHoraire(String tauxHoraire) {
        this.tauxHoraire = tauxHoraire;
    }

    public List<String> getCompetences() {
        return competences;
    }

    public void setCompetences(List<String> competences) {
        this.competences = competences;
    }

    public String getLienTest() {
        return lienTest;
    }

    public void setLienTest(String lienTest) {
        this.lienTest = lienTest;
    }


  
}
