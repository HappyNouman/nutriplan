// Mirrors the backend's AdminMealResponse and MealRequest.
import { MealType } from '../plan/plan.models';

export interface AdminMeal {
  id: number;
  name: string;
  mealType: MealType;
  description: string | null;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
  disabled: boolean;
}

export interface MealRequest {
  name: string;
  mealType: MealType;
  description: string;
  calories: number;
  proteinG: number;
  carbsG: number;
  fatG: number;
}
