import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Sale, SaleRequest } from '../../models/sale.model';

@Injectable({ providedIn: 'root' })
export class SaleService {

  private apiUrl = 'http://localhost:8080/api/sales';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Sale[]> {
    return this.http.get<Sale[]>(this.apiUrl);
  }

  getById(id: number): Observable<Sale> {
    return this.http.get<Sale>(`${this.apiUrl}/${id}`);
  }

  getByUser(userId: number): Observable<Sale[]> {
    return this.http.get<Sale[]>(`${this.apiUrl}/user/${userId}`);
  }

  getSummary(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/reports/summary`);
  }

  create(request: SaleRequest): Observable<Sale> {
    return this.http.post<Sale>(this.apiUrl, request);
  }

  cancel(id: number): Observable<Sale> {
    return this.http.put<Sale>(`${this.apiUrl}/${id}/cancel`, {});
  }

  delete(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/${id}`,
      { responseType: 'text' });
  }
}