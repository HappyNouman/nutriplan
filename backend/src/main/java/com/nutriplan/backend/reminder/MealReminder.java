package com.nutriplan.backend.reminder;

import com.nutriplan.backend.meal.MealType;
import com.nutriplan.backend.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

/** The reminder time for one meal of the day (e.g. lunch at 12:30) of one user. */
@Entity
@Table(name = "meal_reminders",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "meal_type"}))
@Getter @Setter
@NoArgsConstructor
public class MealReminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    // "time" is a reserved word in some databases, so the column has another name
    @Column(name = "remind_at", nullable = false)
    private LocalTime time;

    @Column(nullable = false)
    private boolean enabled;

    public MealReminder(User user, MealType mealType) {
        this.user = user;
        this.mealType = mealType;
    }
}
