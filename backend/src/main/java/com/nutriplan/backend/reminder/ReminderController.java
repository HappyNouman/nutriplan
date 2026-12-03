package com.nutriplan.backend.reminder;

import com.nutriplan.backend.reminder.dto.ReminderDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Meal reminder settings of the logged-in user. */
@RestController
@RequestMapping("/api/reminders")
@RequiredArgsConstructor
public class ReminderController {

    private final ReminderService reminderService;

    @GetMapping
    public List<ReminderDto> get(@AuthenticationPrincipal Jwt jwt) {
        return reminderService.get(jwt.getSubject());
    }

    @PutMapping
    public List<ReminderDto> save(@AuthenticationPrincipal Jwt jwt,
                                  @RequestBody List<@Valid ReminderDto> reminders) {
        return reminderService.save(jwt.getSubject(), reminders);
    }
}
