package com.nutriplan.backend.admin.dto;

import com.nutriplan.backend.meal.MealType;
import jakarta.validation.constraints.*;

/** The add / edit meal form. Nutrition values are for one serving. */
public record MealRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull MealType mealType,
        @Size(max = 500) String description,
        @Min(50) @Max(1500) int calories,
        @Min(0) @Max(200) int proteinG,
        @Min(0) @Max(300) int carbsG,
        @Min(0) @Max(150) int fatG
) {
}
