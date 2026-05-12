package tn.esprit.spring.project.models;

public class Proposition {
  private Candidature candidature;
  private OffreEmploi offre;
  
  public Proposition() {
  }
  
  public Candidature getCandidature() {
    return candidature;
  }
  public void setCandidature(Candidature candidature) {
    this.candidature = candidature;
  }
  public OffreEmploi getOffre() {
    return offre;
  }
  public void setOffre(OffreEmploi offre) {
    this.offre = offre;
  }

  public Proposition(Candidature candidature, OffreEmploi offre) {
    this.candidature = candidature;
    this.offre = offre;
  }


  
}
