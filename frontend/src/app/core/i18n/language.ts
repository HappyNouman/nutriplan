export type Lang = 'en' | 'cs';

const LANG_KEY = 'nutriplan.lang';

/** The language saved in this browser. English when nothing was chosen yet. */
export function currentLang(): Lang {
  return localStorage.getItem(LANG_KEY) === 'cs' ? 'cs' : 'en';
}

/**
 * Save the new language and reload the page.
 * After the reload every text, date and number is shown in the new language.
 * (The login is kept, because the token is also in localStorage.)
 */
export function changeLang(lang: Lang): void {
  localStorage.setItem(LANG_KEY, lang);
  location.reload();
}
