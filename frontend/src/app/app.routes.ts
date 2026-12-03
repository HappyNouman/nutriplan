import { Routes } from '@angular/router';
import { adminGuard, authGuard, guestGuard } from './core/auth/auth.guards';
import { t } from './core/i18n/translate';

export const routes: Routes = [
  {
    path: 'login',
    title: t('title.login'),
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    title: t('title.register'),
    canActivate: [guestGuard],
    loadComponent: () => import('./features/auth/register/register').then((m) => m.Register),
  },
  {
    // Everything below needs login and shares the top bar (Shell)
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./features/layout/shell').then((m) => m.Shell),
    children: [
      {
        path: '',
        title: t('title.dashboard'),
        loadComponent: () => import('./features/home/home').then((m) => m.Home),
      },
      {
        path: 'profile',
        title: t('title.profile'),
        loadComponent: () => import('./features/profile/profile').then((m) => m.Profile),
      },
      {
        path: 'plan',
        title: t('title.plan'),
        loadComponent: () => import('./features/plan/plan').then((m) => m.Plan),
      },
      {
        path: 'shopping',
        title: t('title.shopping'),
        loadComponent: () => import('./features/shopping/shopping').then((m) => m.Shopping),
      },
      {
        path: 'progress',
        title: t('title.progress'),
        loadComponent: () => import('./features/progress/progress').then((m) => m.Progress),
      },
      {
        path: 'reminders',
        title: t('title.reminders'),
        loadComponent: () => import('./features/reminders/reminders').then((m) => m.Reminders),
      },
      {
        path: 'admin',
        title: t('title.admin'),
        canActivate: [adminGuard],
        loadComponent: () => import('./features/admin/admin').then((m) => m.Admin),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
