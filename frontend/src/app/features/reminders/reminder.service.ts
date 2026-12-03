import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_URL } from '../../core/api';
import { t } from '../../core/i18n/translate';
import { MEAL_TYPE_LABELS, MealType, todayIso } from '../plan/plan.models';
import { PlanService } from '../plan/plan.service';

/** Mirrors the backend's ReminderDto. The time is "HH:mm" (the backend may add ":00"). */
export interface Reminder {
  mealType: MealType;
  time: string;
  enabled: boolean;
}

/**
 * Loads the reminder settings and "sends" the reminders:
 * every 20 seconds it checks the clock, and when a reminder time comes it shows a message
 * in the app and, if the user allowed it, a browser notification.
 * It runs while NutriPlan is open (started by the Shell, the layout of all logged-in pages).
 */
@Injectable({ providedIn: 'root' })
export class ReminderService {
  private readonly http = inject(HttpClient);
  private readonly planService = inject(PlanService);

  /** The reminder message shown at the top of the page, or null. */
  readonly message = signal<string | null>(null);

  private reminders: Reminder[] = [];
  private shown: string[] = []; // e.g. "2026-12-03 LUNCH", so each reminder is shown once a day
  private timer: ReturnType<typeof setInterval> | null = null;

  get(): Observable<Reminder[]> {
    return this.http.get<Reminder[]>(`${API_URL}/reminders`).pipe(tap((list) => (this.reminders = list)));
  }

  save(reminders: Reminder[]): Observable<Reminder[]> {
    return this.http.put<Reminder[]>(`${API_URL}/reminders`, reminders).pipe(tap((list) => (this.reminders = list)));
  }

  start(): void {
    this.stop();
    this.get().subscribe({ error: () => {} });
    this.timer = setInterval(() => this.check(), 20_000);
  }

  stop(): void {
    if (this.timer !== null) {
      clearInterval(this.timer);
      this.timer = null;
    }
  }

  /** Shows the reminder for one meal now (also used by the "test" button). */
  remind(mealType: MealType): void {
    const mealLabel = MEAL_TYPE_LABELS[mealType];
    // Find today's meal of this type in the plan, so the message can say what to eat
    this.planService.current().subscribe({
      next: (plan) => {
        let text = t('reminder.messageNoPlan', { meal: mealLabel });
        const today = plan?.days.find((d) => d.date === todayIso());
        const meal = today?.meals.find((m) => m.mealType === mealType);
        if (meal) {
          text = t('reminder.message', { meal: mealLabel, name: meal.name });
        }
        this.show(text);
      },
      error: () => this.show(t('reminder.messageNoPlan', { meal: mealLabel })),
    });
  }

  private check(): void {
    const now = new Date();
    const hhmm = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    for (const r of this.reminders) {
      const key = `${todayIso()} ${r.mealType}`;
      if (r.enabled && r.time.substring(0, 5) === hhmm && !this.shown.includes(key)) {
        this.shown.push(key);
        this.remind(r.mealType);
      }
    }
  }

  private show(text: string): void {
    this.message.set(text);
    if ('Notification' in window && Notification.permission === 'granted') {
      new Notification('NutriPlan', { body: text });
    }
  }
}
