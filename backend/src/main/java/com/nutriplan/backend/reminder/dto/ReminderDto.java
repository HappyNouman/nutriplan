package com.nutriplan.backend.reminder.dto;

import com.nutriplan.backend.meal.MealType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalTime;

/** One reminder, used both in the request and in the response. The time is sent as "12:30". */
public record ReminderDto(@NotNull MealType mealType, @NotNull LocalTime time, boolean enabled) {
}
