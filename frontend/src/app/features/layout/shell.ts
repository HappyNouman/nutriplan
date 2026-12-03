import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { LanguageSwitcher } from '../../core/i18n/language-switcher';
import { TranslatePipe } from '../../core/i18n/translate';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { ReminderService } from '../reminders/reminder.service';

/**
 * Layout for every page that needs login: top bar (logo, navigation, user, logout)
 * and the current page below it in <router-outlet>.
 */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, TranslatePipe, LanguageSwitcher],
  templateUrl: './shell.html',
  styleUrl: './shell.css',
})
export class Shell implements OnInit, OnDestroy {
  protected readonly auth = inject(AuthService);
  protected readonly reminders = inject(ReminderService);

  ngOnInit(): void {
    // Refresh the user from the backend; if the token is invalid the interceptor logs out.
    this.auth.loadMe().subscribe({ error: () => {} });
    // Meal reminders are checked while any logged-in page is open
    this.reminders.start();
  }

  ngOnDestroy(): void {
    // After logout the Shell is closed, so the reminders stop
    this.reminders.stop();
    this.reminders.message.set(null);
  }

  protected initial(): string {
    return this.auth.user()?.fullName.charAt(0) ?? '';
  }
}
