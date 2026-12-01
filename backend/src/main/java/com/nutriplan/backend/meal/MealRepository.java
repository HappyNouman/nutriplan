package com.nutriplan.backend.meal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealRepository extends JpaRepository<Meal, Long> {

    /** Spring Data writes the query from the method name: SELECT ... FROM meals WHERE disabled = false */
    List<Meal> findByDisabledFalse();

    boolean existsByName(String name);
}
