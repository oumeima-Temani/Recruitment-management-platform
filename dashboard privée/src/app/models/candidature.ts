import { ResultatTest } from './resultat-test';

export interface Candidature {
  id: number;
  nomComplet: string;
  email: string;
  telephone: string;
  posteSouhaite: string;
  lieuResidence: string;
  lettreMotivation: string;
  cvFileName: string;
  etat?: string; 
  processInstanceId?: string;
  note?: string;
  feedback?: string;
  decision?: string;
  score: number; //score de test
  createdAt: string;  
  noteManager?: number;
  feedbackManager?: string;
  decisionManager?: boolean;
  domaine: string;
  expertAffecte?: number;

  resultats?: ResultatTest[];

}

