import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User, RegisterRequest } from '../../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getAll(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/users`);
  }

  getById(id: number): Observable<User> {
    return this.http.get<User>(`${this.apiUrl}/users/${id}`);
  }

  register(request: RegisterRequest): Observable<User> {
    return this.http.post<User>(
      `${this.apiUrl}/auth/register`, request);
  }

  update(id: number, request: RegisterRequest): Observable<User> {
    return this.http.put<User>(
      `${this.apiUrl}/users/${id}`, request);
  }

  delete(id: number): Observable<string> {
    return this.http.delete(`${this.apiUrl}/users/${id}`,
      { responseType: 'text' });
  }
}