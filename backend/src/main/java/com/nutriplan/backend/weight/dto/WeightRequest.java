package com.nutriplan.backend.weight.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

/** The weight for this week. Same limits as in the health profile. */
public record WeightRequest(@NotNull @DecimalMin("30") @DecimalMax("300") Double weightKg) {
}
