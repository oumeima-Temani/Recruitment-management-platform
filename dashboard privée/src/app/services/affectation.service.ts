import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { User } from '../models/user';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class AffectationService {
  private api = 'http://localhost:8080/api/affectations';
  private userApi = 'http://localhost:8080/api/auth/AllUsers';

  constructor(private http: HttpClient ,  private tokenStorage: TokenStorageService) {}

  //envoyer l’affectation
  affecter(candidatureId: number, demandeId: number): Observable<any> {
    const params = new HttpParams()
      .set('candidatureId', candidatureId.toString())
      .set('demandeId',    demandeId.toString());
    return this.http.post(`${this.api}`, null, { params });
  }

  //récupérer la liste des experts techniques
  getExpertsDisponibles(): Observable<User[]> {
    return this.http.get<User[]>(this.userApi, {
      params: new HttpParams().set('roles', 'EXPERT_TECHNIQUE')
    });
  }

  /** Vide toutes les affectations (requires Bearer token) */
  clearAll(): Observable<void> {
    const token = this.tokenStorage.getToken(); // votre JWT
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.delete<void>(`${this.api}/deleteAll`, { headers });
  }

}
