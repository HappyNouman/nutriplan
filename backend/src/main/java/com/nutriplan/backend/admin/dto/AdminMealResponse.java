package com.nutriplan.backend.admin.dto;

import com.nutriplan.backend.meal.Meal;
import com.nutriplan.backend.meal.MealType;

/** A meal as the admin sees it, including whether it is disabled. */
public record AdminMealResponse(Long id, String name, MealType mealType, String description,
                                int calories, int proteinG, int carbsG, int fatG, boolean disabled) {

    public static AdminMealResponse from(Meal m) {
        return new AdminMealResponse(m.getId(), m.getName(), m.getMealType(), m.getDescription(),
                m.getCalories(), m.getProteinG(), m.getCarbsG(), m.getFatG(), m.isDisabled());
    }
}
