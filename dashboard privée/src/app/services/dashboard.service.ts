// src/app/services/dashboard.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private apiUrl = 'http://localhost:8080/api/dashboard';

  constructor(private http: HttpClient) {}


  getTotalOffers(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/totalOffers`);
  }

  getTotalCandidatures(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/totalCandidatures`);
  }

  getTotalUsers(): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/totalUsers`);
  }

  getProcessStats(): Observable<{ actifs: number; termines: number }> {
    return this.http.get<{ actifs: number; termines: number }>(`${this.apiUrl}/processStats`);
  }
}
