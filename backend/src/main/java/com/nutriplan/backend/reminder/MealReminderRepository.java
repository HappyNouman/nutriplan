package com.nutriplan.backend.reminder;

import com.nutriplan.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MealReminderRepository extends JpaRepository<MealReminder, Long> {
    List<MealReminder> findByUser(User user);
}
