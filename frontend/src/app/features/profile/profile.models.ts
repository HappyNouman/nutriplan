import { ActivityLevel, Gender, Goal } from '../../core/auth/auth.models';
import { t } from '../../core/i18n/translate';

/** Mirrors the backend's HealthProfileRequest. */
export interface HealthProfileRequest {
  gender: Gender;
  age: number;
  heightCm: number;
  weightKg: number;
  activityLevel: ActivityLevel;
  goal: Goal;
}

/** Mirrors the backend's HealthProfileResponse. Numbers are null until the profile is complete. */
export interface HealthProfile {
  gender: Gender | null;
  age: number | null;
  heightCm: number | null;
  weightKg: number | null;
  activityLevel: ActivityLevel | null;
  goal: Goal | null;
  complete: boolean;
  bmr: number | null;
  tdee: number | null;
  dailyCalories: number | null;
  proteinG: number | null;
  carbsG: number | null;
  fatG: number | null;
  bmi: number | null;
}

/** Labels shown in the form, in the order they appear. */
export const ACTIVITY_OPTIONS: { value: ActivityLevel; label: string; hint: string }[] = [
  { value: 'SEDENTARY', label: t('activity.sedentary'), hint: t('activity.sedentaryHint') },
  { value: 'LIGHT', label: t('activity.light'), hint: t('activity.lightHint') },
  { value: 'MODERATE', label: t('activity.moderate'), hint: t('activity.moderateHint') },
  { value: 'ACTIVE', label: t('activity.active'), hint: t('activity.activeHint') },
  { value: 'VERY_ACTIVE', label: t('activity.veryActive'), hint: t('activity.veryActiveHint') },
];

export const GOAL_OPTIONS: { value: Goal; label: string; hint: string; icon: string }[] = [
  { value: 'LOSE_WEIGHT', label: t('goal.lose'), hint: t('goal.loseHint'), icon: '🔥' },
  { value: 'MAINTAIN', label: t('goal.maintain'), hint: t('goal.maintainHint'), icon: '⚖️' },
  { value: 'GAIN_MUSCLE', label: t('goal.gain'), hint: t('goal.gainHint'), icon: '💪' },
];
