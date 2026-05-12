package tn.esprit.spring.project.models;

import java.util.List;

public class DemandeExpertReponse {
    private Long id;
    private String domaine;
    private List<String> competences;
    private int nombrePlaces;
    private String statut;
    private String dateDemande;
    private String expertUsername;
    private String projetTitre;


    public DemandeExpertReponse(DemandeExpert demande) {
        this.id = demande.getId();
        this.domaine = demande.getDomaine();
        this.competences = demande.getCompetences();
        this.nombrePlaces = demande.getNombrePlaces();
        this.statut = demande.getStatut().name();
        this.dateDemande = demande.getDateDemande().toString();
        this.expertUsername = demande.getExpert().getUsername(); 
        this.projetTitre = demande.getProjet().getTitre();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public int getNombrePlaces() {
        return nombrePlaces;
    }

    public void setNombrePlaces(int nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getDateDemande() {
        return dateDemande;
    }

    public void setDateDemande(String dateDemande) {
        this.dateDemande = dateDemande;
    }

    public String getExpertUsername() {
        return expertUsername;
    }

    public void setExpertUsername(String expertUsername) {
        this.expertUsername = expertUsername;
    }

    public String getProjetTitre() {
        return projetTitre;
    }

    public void setProjetTitre(String projetTitre) {
        this.projetTitre = projetTitre;
    }

   
}
