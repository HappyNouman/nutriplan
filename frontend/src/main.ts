import { bootstrapApplication } from '@angular/platform-browser';
import { appConfig } from './app/app.config';
import { App } from './app/app';
import { currentLang } from './app/core/i18n/language';

// Tell the browser (and screen readers) which language the page is in
document.documentElement.lang = currentLang();

bootstrapApplication(App, appConfig)
  .catch((err) => console.error(err));
