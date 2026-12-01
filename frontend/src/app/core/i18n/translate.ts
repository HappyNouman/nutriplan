import { Pipe, PipeTransform } from '@angular/core';
import { currentLang } from './language';
import { CS, EN, TranslationKey } from './translations';

/** The dictionary of the current language (chosen once, when the app starts). */
const dictionary = currentLang() === 'cs' ? CS : EN;

/**
 * Translate a key, e.g. t('nav.plan') → "Meal plan" or "Jídelníček".
 * {name} in the text is replaced by params, e.g. t('home.hi', { name: 'Mona' }) → "Hi Mona 👋".
 */
export function t(key: TranslationKey, params: Record<string, string | number | null> = {}): string {
  let text: string = dictionary[key];
  for (const [name, value] of Object.entries(params)) {
    text = text.replace(`{${name}}`, String(value ?? ''));
  }
  return text;
}

/** The same thing for templates: {{ 'nav.plan' | t }} */
@Pipe({ name: 't' })
export class TranslatePipe implements PipeTransform {
  transform(key: TranslationKey, params?: Record<string, string | number | null>): string {
    return t(key, params);
  }
}
