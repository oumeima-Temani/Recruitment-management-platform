import { Candidature } from "./candidature";
import { OffreEmploi } from "./offre-emploi.model";

export interface Proposition {
  candidature: Candidature;
  offre: OffreEmploi;
}
