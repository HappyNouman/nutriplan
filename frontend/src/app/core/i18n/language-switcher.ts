import { Component } from '@angular/core';
import { changeLang, currentLang, Lang } from './language';
import { TranslatePipe } from './translate';

/** The "EN | CS" buttons. Used in the top bar and on the login / register pages. */
@Component({
  selector: 'app-language-switcher',
  imports: [TranslatePipe],
  template: `
    <div class="switcher" role="group" [attr.aria-label]="'language.label' | t">
      <button type="button" [class.active]="lang === 'en'" (click)="choose('en')">EN</button>
      <button type="button" [class.active]="lang === 'cs'" (click)="choose('cs')">CS</button>
    </div>
  `,
  styles: `
    .switcher {
      display: inline-flex;
      border: 1px solid var(--border);
      border-radius: 8px;
      overflow: hidden;
      background: var(--surface);
    }
    button {
      border: none;
      background: none;
      font: inherit;
      font-size: 0.8rem;
      font-weight: 700;
      padding: 6px 10px;
      color: var(--text-muted);
      cursor: pointer;
    }
    button.active {
      background: var(--green-100);
      color: var(--green-900);
    }
  `,
})
export class LanguageSwitcher {
  protected readonly lang = currentLang();

  protected choose(lang: Lang): void {
    if (lang !== this.lang) {
      changeLang(lang);
    }
  }
}
