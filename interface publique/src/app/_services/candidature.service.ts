import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { HttpHeaders } from '@angular/common/http';
import { TokenStorageService } from './token-storage.service';
import { Candidature } from '../models/candidature';
import { Proposition } from '../models/Proposition';


@Injectable({
  providedIn: 'root'
})
export class CandidatureService {
  private apiUrl = 'http://localhost:8080/api/candidatures';

  constructor(private http: HttpClient,private tokenStorage: TokenStorageService) {}


  postCandidature(formData: FormData): Observable<any> {
    return this.http.post(`${this.apiUrl}/submit`, formData);
  }


  getProposition(email: string): Observable<Proposition|null> {
    return this.http.get<Proposition>(
      `${this.apiUrl}/proposition/${email}`,
      { observe: 'response' }
    ).pipe(
      map(resp => resp.status === 204 ? null : resp.body!)
    );
  }

  
  planifierReponse(email: string, accepte: boolean): Observable<any> {
    const params = new HttpParams()
      .set('email', email)
      .set('accepte', accepte.toString());
    return this.http.post(
      `${this.apiUrl}/proposition/repondre`,
      null,
      { params }
    );
  }
  
}
