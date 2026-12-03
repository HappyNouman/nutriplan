package com.nutriplan.backend.weight.dto;

import com.nutriplan.backend.weight.WeightEntry;

import java.time.LocalDate;

public record WeightResponse(LocalDate weekStart, double weightKg) {

    public static WeightResponse of(WeightEntry entry) {
        return new WeightResponse(entry.getWeekStart(), entry.getWeightKg());
    }
}
