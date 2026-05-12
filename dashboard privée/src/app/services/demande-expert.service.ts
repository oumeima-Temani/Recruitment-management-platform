import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { DemandeExpert } from '../models/DemandeExpert';
import { StatutDemande } from '../models/statut-demande.enum';


@Injectable({ providedIn: 'root' })
export class DemandeExpertService {
  private apiUrl = 'http://localhost:8080/api/demandes-expert';

  constructor(private http: HttpClient) {}


  /** passer une demande*/
  createDemande(demande: DemandeExpert): Observable<DemandeExpert> {
    return this.http.post<DemandeExpert>(this.apiUrl, demande);
  }


  /** Récupère la liste des demandes de l’expert connecté */
  getMesDemandes(): Observable<DemandeExpert[]> {
    return this.http.get<DemandeExpert[]>(`${this.apiUrl}/mesDemandes`);
  }

  /** Récupère la liste des demandes ouvertes (pour RH) */
  getOpenDemandes(): Observable<DemandeExpert[]> {
    return this.http.get<DemandeExpert[]>(`${this.apiUrl}/open`);
  }

    
  changeStatut(id: number, statut: StatutDemande): Observable<DemandeExpert> {
    const params = new HttpParams().set('statut', statut);
    return this.http.put<DemandeExpert>(`${this.apiUrl}/${id}/status`, null, { params });
  }


}
