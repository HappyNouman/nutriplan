package com.nutriplan.backend.reminder;

import com.nutriplan.backend.meal.MealType;
import com.nutriplan.backend.reminder.dto.ReminderDto;
import com.nutriplan.backend.user.User;
import com.nutriplan.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Reminder settings: one time per meal of the day. The backend only stores them;
 * the frontend reads them and shows the reminder when the time comes.
 */
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final MealReminderRepository reminderRepository;
    private final UserRepository userRepository;

    /** Always returns the 4 meals in order. Meals the user never saved get a default time and are off. */
    @Transactional(readOnly = true)
    public List<ReminderDto> get(String email) {
        List<MealReminder> saved = reminderRepository.findByUser(findUser(email));

        List<ReminderDto> result = new ArrayList<>();
        for (MealType type : MealType.values()) {
            MealReminder reminder = find(saved, type);
            if (reminder == null) {
                result.add(new ReminderDto(type, defaultTime(type), false));
            } else {
                result.add(new ReminderDto(type, reminder.getTime(), reminder.isEnabled()));
            }
        }
        return result;
    }

    @Transactional
    public List<ReminderDto> save(String email, List<ReminderDto> reminders) {
        User user = findUser(email);
        List<MealReminder> saved = reminderRepository.findByUser(user);

        for (ReminderDto dto : reminders) {
            MealReminder reminder = find(saved, dto.mealType());
            if (reminder == null) {
                reminder = new MealReminder(user, dto.mealType());
                saved.add(reminder);
            }
            reminder.setTime(dto.time());
            reminder.setEnabled(dto.enabled());
            reminderRepository.save(reminder);
        }
        return get(email);
    }

    private static MealReminder find(List<MealReminder> reminders, MealType type) {
        for (MealReminder r : reminders) {
            if (r.getMealType() == type) {
                return r;
            }
        }
        return null;
    }

    static LocalTime defaultTime(MealType type) {
        return switch (type) {
            case BREAKFAST -> LocalTime.of(8, 0);
            case LUNCH -> LocalTime.of(12, 30);
            case DINNER -> LocalTime.of(18, 30);
            case SNACK -> LocalTime.of(16, 0);
        };
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "error.user.notFound"));
    }
}
