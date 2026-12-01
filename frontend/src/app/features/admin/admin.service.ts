import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../../core/api';
import { AdminMeal, MealRequest } from './admin.models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);
  private readonly url = `${API_URL}/admin/meals`;

  list(): Observable<AdminMeal[]> {
    return this.http.get<AdminMeal[]>(this.url);
  }

  create(meal: MealRequest): Observable<AdminMeal> {
    return this.http.post<AdminMeal>(this.url, meal);
  }

  update(id: number, meal: MealRequest): Observable<AdminMeal> {
    return this.http.put<AdminMeal>(`${this.url}/${id}`, meal);
  }

  disable(id: number): Observable<AdminMeal> {
    return this.http.post<AdminMeal>(`${this.url}/${id}/disable`, null);
  }

  enable(id: number): Observable<AdminMeal> {
    return this.http.post<AdminMeal>(`${this.url}/${id}/enable`, null);
  }
}
