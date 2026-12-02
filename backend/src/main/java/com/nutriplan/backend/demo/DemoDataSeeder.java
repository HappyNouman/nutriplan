package com.nutriplan.backend.demo;

import com.nutriplan.backend.auth.AuthService;
import com.nutriplan.backend.auth.dto.RegisterRequest;
import com.nutriplan.backend.profile.HealthProfileService;
import com.nutriplan.backend.profile.dto.HealthProfileRequest;
import com.nutriplan.backend.user.ActivityLevel;
import com.nutriplan.backend.user.Gender;
import com.nutriplan.backend.user.Goal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Only in demo mode (profile "demo"): creates two accounts so the app can be tried right away.
 * It uses the normal register and profile services, so the accounts are made exactly like real ones.
 */
@Slf4j
@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataSeeder implements ApplicationRunner {

    static final String PASSWORD = "demo1234";

    private final AuthService authService;
    private final HealthProfileService profileService;

    @Override
    public void run(ApplicationArguments args) {
        // Becomes ADMIN because application-demo.properties sets app.admin-email to this address
        authService.register(new RegisterRequest("Demo Admin", "admin@nutriplan.demo", PASSWORD));

        // A normal user whose profile is already filled in, so "Generate my plan" works at once
        authService.register(new RegisterRequest("Demo User", "user@nutriplan.demo", PASSWORD));
        profileService.update("user@nutriplan.demo", new HealthProfileRequest(
                Gender.FEMALE, 27, 165.0, 68.0, ActivityLevel.MODERATE, Goal.LOSE_WEIGHT));

        log.info("Demo mode: log in as admin@nutriplan.demo or user@nutriplan.demo (password {})", PASSWORD);
    }
}
