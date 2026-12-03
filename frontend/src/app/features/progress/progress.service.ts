import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_URL } from '../../core/api';

/** One saved weight (mirrors the backend's WeightResponse). */
export interface WeightEntry {
  weekStart: string; // Monday of the week, "2026-11-30"
  weightKg: number;
}

@Injectable({ providedIn: 'root' })
export class ProgressService {
  private readonly http = inject(HttpClient);

  /** All weights, oldest week first. */
  history(): Observable<WeightEntry[]> {
    return this.http.get<WeightEntry[]>(`${API_URL}/weights`);
  }

  /** Saves this week's weight and returns the whole history. */
  saveThisWeek(weightKg: number): Observable<WeightEntry[]> {
    return this.http.put<WeightEntry[]>(`${API_URL}/weights`, { weightKg });
  }
}
