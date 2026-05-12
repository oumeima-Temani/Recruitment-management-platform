package tn.esprit.spring.project.models;

public class OffreWithCandidatureCount {
    private Long id;
    private String titrePoste;
    private String nomEntreprise;
    private String ville;
    private String pays;
    private String salaire;
    private Enum<?> typeContrat;
    private String image;
    private Long candidatureCount;

    
    public OffreWithCandidatureCount() {
    }

    public OffreWithCandidatureCount(Long id, String titrePoste, String nomEntreprise, String ville, String pays,
                                     String salaire, Enum<?> typeContrat, String image, Long candidatureCount) {
        this.id = id;
        this.titrePoste = titrePoste;
        this.nomEntreprise = nomEntreprise;
        this.ville = ville;
        this.pays = pays;
        this.salaire = salaire;
        this.typeContrat = typeContrat;
        this.image = image;
        this.candidatureCount = candidatureCount;
    }

    //getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitrePoste() {
        return titrePoste;
    }

    public void setTitrePoste(String titrePoste) {
        this.titrePoste = titrePoste;
    }

    public String getNomEntreprise() {
        return nomEntreprise;
    }

    public void setNomEntreprise(String nomEntreprise) {
        this.nomEntreprise = nomEntreprise;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getSalaire() {
        return salaire;
    }

    public void setSalaire(String salaire) {
        this.salaire = salaire;
    }

    public Enum<?> getTypeContrat() {
        return typeContrat;
    }

    public void setTypeContrat(Enum<?> typeContrat) {
        this.typeContrat = typeContrat;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Long getCandidatureCount() {
        return candidatureCount;
    }

    public void setCandidatureCount(Long candidatureCount) {
        this.candidatureCount = candidatureCount;
    }

    
}
