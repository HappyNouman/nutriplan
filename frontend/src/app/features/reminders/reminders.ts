import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { errorMessage } from '../../core/http-errors';
import { TranslatePipe } from '../../core/i18n/translate';
import { MEAL_TYPE_LABELS } from '../plan/plan.models';
import { Reminder, ReminderService } from './reminder.service';

@Component({
  selector: 'app-reminders',
  imports: [FormsModule, TranslatePipe],
  templateUrl: './reminders.html',
  styleUrl: './reminders.css',
})
export class Reminders implements OnInit {
  protected readonly reminderService = inject(ReminderService);
  protected readonly mealLabels = MEAL_TYPE_LABELS;

  protected readonly reminders = signal<Reminder[]>([]);
  protected readonly loading = signal(true);
  protected readonly saving = signal(false);
  protected readonly saved = signal(false);
  protected readonly error = signal<string | null>(null);

  /** "default", "granted" or "denied"; "unsupported" if the browser has no notifications. */
  protected readonly permission = signal('Notification' in window ? Notification.permission : 'unsupported');

  ngOnInit(): void {
    this.reminderService.get().subscribe({
      next: (list) => {
        // The time input needs "HH:mm"
        this.reminders.set(list.map((r) => ({ ...r, time: r.time.substring(0, 5) })));
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  protected save(): void {
    this.saving.set(true);
    this.saved.set(false);
    this.error.set(null);
    this.reminderService.save(this.reminders()).subscribe({
      next: () => {
        this.saving.set(false);
        this.saved.set(true);
      },
      error: (err) => {
        this.error.set(errorMessage(err));
        this.saving.set(false);
      },
    });
  }

  protected allowNotifications(): void {
    Notification.requestPermission().then((result) => this.permission.set(result));
  }
}
