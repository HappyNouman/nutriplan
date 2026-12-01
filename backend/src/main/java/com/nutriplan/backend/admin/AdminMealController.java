package com.nutriplan.backend.admin;

import com.nutriplan.backend.admin.dto.AdminMealResponse;
import com.nutriplan.backend.admin.dto.MealRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin panel: manage meals.
 * Only users with the ADMIN role can call these (see SecurityConfig: /api/admin/**).
 */
@RestController
@RequestMapping("/api/admin/meals")
@RequiredArgsConstructor
public class AdminMealController {

    private final AdminMealService adminMealService;

    @GetMapping
    public List<AdminMealResponse> list() {
        return adminMealService.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminMealResponse create(@Valid @RequestBody MealRequest request) {
        return adminMealService.create(request);
    }

    @PutMapping("/{id}")
    public AdminMealResponse update(@PathVariable Long id, @Valid @RequestBody MealRequest request) {
        return adminMealService.update(id, request);
    }

    @PostMapping("/{id}/disable")
    public AdminMealResponse disable(@PathVariable Long id) {
        return adminMealService.disable(id);
    }

    @PostMapping("/{id}/enable")
    public AdminMealResponse enable(@PathVariable Long id) {
        return adminMealService.enable(id);
    }
}
