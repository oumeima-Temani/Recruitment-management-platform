export interface DemandeExpert {
  id: number;
  projetTitre: string;
  expertUsername: string;
  domaine: string;
  competences: string[];
  nombrePlaces: number;
  dateDemande?: string;
  statut: string;
  candidatureId: number;
  candidatNom: string;      
  expertId: number;         
  projetId: number;
}
