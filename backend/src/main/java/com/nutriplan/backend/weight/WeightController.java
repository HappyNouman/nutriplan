package com.nutriplan.backend.weight;

import com.nutriplan.backend.weight.dto.WeightRequest;
import com.nutriplan.backend.weight.dto.WeightResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Weekly weight tracking of the logged-in user. */
@RestController
@RequestMapping("/api/weights")
@RequiredArgsConstructor
public class WeightController {

    private final WeightService weightService;

    @GetMapping
    public List<WeightResponse> history(@AuthenticationPrincipal Jwt jwt) {
        return weightService.history(jwt.getSubject());
    }

    /** Saves this week's weight and returns the whole history, so the chart can be redrawn. */
    @PutMapping
    public List<WeightResponse> saveThisWeek(@AuthenticationPrincipal Jwt jwt,
                                             @Valid @RequestBody WeightRequest request) {
        return weightService.saveThisWeek(jwt.getSubject(), request.weightKg());
    }
}
