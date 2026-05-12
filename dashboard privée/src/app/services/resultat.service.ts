import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { ResultatTest } from '../models/resultat-test';
import { TokenStorageService } from './token-storage.service';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ResultatService {
  private apiUrl = 'http://localhost:8080/api/resultats';

  constructor(private http: HttpClient, private tokenStorage: TokenStorageService) {}
  

  getAll(): Observable<ResultatTest[]> {
    return this.http.get<ResultatTest[]>(this.apiUrl);
  }

  saveResultat(resultat: any): Observable<any> {
    const token = this.tokenStorage.getToken();
    const headers = new HttpHeaders().set('Authorization', `Bearer ${token}`);
    return this.http.post('http://localhost:8080/api/resultats/ajouter', resultat, { headers });
  }
  

  updateResultat(resultat: ResultatTest): Observable<ResultatTest> {
    return this.http.put<ResultatTest>('http://localhost:8080/api/resultats/update', resultat);
  }

  deleteAll(): Observable<any> {
    return this.http.delete(`${this.apiUrl}/deleteAll`);
  }

  deleteResultat(id: number): Observable<any> {
    return this.http.delete(`${this.apiUrl}/${id}`);
  }
  
  
  
}