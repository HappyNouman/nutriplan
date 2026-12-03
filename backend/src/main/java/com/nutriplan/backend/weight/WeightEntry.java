package com.nutriplan.backend.weight;

import com.nutriplan.backend.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** One weight per user per week (the week is stored as its Monday). */
@Entity
@Table(name = "weight_entries",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "week_start"}))
@Getter @Setter
@NoArgsConstructor
public class WeightEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "week_start", nullable = false)
    private LocalDate weekStart;

    @Column(nullable = false)
    private double weightKg;

    public WeightEntry(User user, LocalDate weekStart) {
        this.user = user;
        this.weekStart = weekStart;
    }
}
