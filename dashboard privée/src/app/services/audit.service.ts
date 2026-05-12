import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface AuditLog {
  id: number;
  candidatureId: number;
  timestamp: string;
  username: string;
  action: string;
  details: string;
}

@Injectable({ providedIn: 'root' })
export class AuditService {

  constructor(private http: HttpClient) {}

  /** Récupère l’historique pour une candidature donnée */
  getHistory(candidatureId: number): Observable<AuditLog[]> {
    return this.http.get<AuditLog[]>(
      `http://localhost:8080/api/candidatures/history/${candidatureId}`
    );
  }
}

