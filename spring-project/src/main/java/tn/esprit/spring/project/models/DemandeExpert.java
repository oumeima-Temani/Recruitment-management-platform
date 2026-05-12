package tn.esprit.spring.project.models;

import java.time.LocalDateTime;
import java.util.List;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "demandes_expert")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
public class DemandeExpert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projet_id", nullable = false)
    private Projet projet;

    @Column(nullable = false)
    private String domaine;

    @ElementCollection
    @CollectionTable(name = "demande_expert_skills", joinColumns = @JoinColumn(name = "demande_id"))
    @Column(name = "skill", nullable = false)
    private List<String> competences;

    @Column(nullable = false)
    private int nombrePlaces;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    private User expert;

    @Column(nullable = false)
    private LocalDateTime dateDemande = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut ;

     @Column(name = "nb_candidats_affectes", nullable = false)
    private Integer nbCandidatsAffectes = 0;


    public DemandeExpert() {
    }


    public DemandeExpert(Long id, Projet projet, String domaine, List<String> competences, int nombrePlaces,
            int nbCandidatsAffectes, User expert, LocalDateTime dateDemande, StatutDemande statut) {
        this.id = id;
        this.projet = projet;
        this.domaine = domaine;
        this.competences = competences;
        this.nombrePlaces = nombrePlaces;
        this.nbCandidatsAffectes = nbCandidatsAffectes;
        this.expert = expert;
        this.dateDemande = dateDemande;
        this.statut = statut;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Projet getProjet() {
        return projet;
    }

    public void setProjet(Projet projet) {
        this.projet = projet;
    }

    public String getDomaine() {
        return domaine;
    }

    public void setDomaine(String domaine) {
        this.domaine = domaine;
    }

    public List<String> getCompetences() {
        return competences;
    }

    public void setCompetences(List<String> competences) {
        this.competences = competences;
    }

    public Integer getNombrePlaces() {
        return nombrePlaces;
    }

    public void setNombrePlaces(Integer nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    public User getExpert() {
        return expert;
    }

    public void setExpert(User expert) {
        this.expert = expert;
    }

    public LocalDateTime getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(LocalDateTime dateDemande) {
        this.dateDemande = dateDemande;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }


    public void setNombrePlaces(int nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }


    public Integer getNbCandidatsAffectes() {
        return nbCandidatsAffectes;
    }
    public void setNbCandidatsAffectes(Integer nb) {
        this.nbCandidatsAffectes = nb;
    }

    
 
}
