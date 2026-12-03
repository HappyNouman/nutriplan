package com.nutriplan.backend.weight;

import com.nutriplan.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeightEntryRepository extends JpaRepository<WeightEntry, Long> {
    List<WeightEntry> findByUserOrderByWeekStartAsc(User user);

    Optional<WeightEntry> findByUserAndWeekStart(User user, LocalDate weekStart);
}
