package com.nutriplan.backend.admin;

import com.nutriplan.backend.admin.dto.AdminMealResponse;
import com.nutriplan.backend.admin.dto.MealRequest;
import com.nutriplan.backend.meal.Meal;
import com.nutriplan.backend.meal.MealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminMealService {

    /** Swap needs at least 2 meals of a type (the current one and something to swap to). */
    static final int MIN_ACTIVE_PER_TYPE = 2;

    private final MealRepository mealRepository;

    /** All meals, including disabled ones, sorted by type (breakfast first) then by name. */
    @Transactional(readOnly = true)
    public List<AdminMealResponse> list() {
        List<Meal> meals = mealRepository.findAll();
        meals.sort(Comparator.comparing(Meal::getMealType).thenComparing(Meal::getName));

        List<AdminMealResponse> result = new ArrayList<>();
        for (Meal meal : meals) {
            result.add(AdminMealResponse.from(meal));
        }
        return result;
    }

    @Transactional
    public AdminMealResponse create(MealRequest request) {
        if (mealRepository.existsByName(request.name().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A meal with this name already exists");
        }
        Meal meal = new Meal();
        copyFields(request, meal);
        mealRepository.save(meal);
        return AdminMealResponse.from(meal);
    }

    @Transactional
    public AdminMealResponse update(Long id, MealRequest request) {
        Meal meal = findMeal(id);
        String newName = request.name().trim();
        // Renaming to the name of ANOTHER meal is not allowed (names are unique)
        if (!newName.equals(meal.getName()) && mealRepository.existsByName(newName)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A meal with this name already exists");
        }
        copyFields(request, meal);
        return AdminMealResponse.from(meal);  // no save() needed: Hibernate saves the changes
    }

    @Transactional
    public AdminMealResponse disable(Long id) {
        Meal meal = findMeal(id);

        // Count the active meals of the same type, so plans can still be made after this one is disabled
        int active = 0;
        for (Meal other : mealRepository.findByDisabledFalse()) {
            if (other.getMealType() == meal.getMealType()) {
                active++;
            }
        }
        if (!meal.isDisabled() && active <= MIN_ACTIVE_PER_TYPE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Keep at least " + MIN_ACTIVE_PER_TYPE + " active meals of this type");
        }

        meal.setDisabled(true);
        return AdminMealResponse.from(meal);
    }

    @Transactional
    public AdminMealResponse enable(Long id) {
        Meal meal = findMeal(id);
        meal.setDisabled(false);
        return AdminMealResponse.from(meal);
    }

    private Meal findMeal(Long id) {
        return mealRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Meal not found"));
    }

    private static void copyFields(MealRequest request, Meal meal) {
        meal.setName(request.name().trim());
        meal.setMealType(request.mealType());
        meal.setDescription(request.description() == null ? null : request.description().trim());
        meal.setCalories(request.calories());
        meal.setProteinG(request.proteinG());
        meal.setCarbsG(request.carbsG());
        meal.setFatG(request.fatG());
    }
}
