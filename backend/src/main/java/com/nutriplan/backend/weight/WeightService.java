package com.nutriplan.backend.weight;

import com.nutriplan.backend.user.User;
import com.nutriplan.backend.user.UserRepository;
import com.nutriplan.backend.weight.dto.WeightResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WeightService {

    private final WeightEntryRepository weightRepository;
    private final UserRepository userRepository;

    /** All weights of the user, oldest week first (the order the chart needs). */
    @Transactional(readOnly = true)
    public List<WeightResponse> history(String email) {
        List<WeightResponse> result = new ArrayList<>();
        for (WeightEntry entry : weightRepository.findByUserOrderByWeekStartAsc(findUser(email))) {
            result.add(WeightResponse.of(entry));
        }
        return result;
    }

    /** Saves the weight for this week. If this week already has a weight, it is replaced. */
    @Transactional
    public List<WeightResponse> saveThisWeek(String email, double weightKg) {
        User user = findUser(email);
        LocalDate weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

        WeightEntry entry = weightRepository.findByUserAndWeekStart(user, weekStart)
                .orElseGet(() -> new WeightEntry(user, weekStart));
        entry.setWeightKg(weightKg);
        weightRepository.save(entry);

        return history(email);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "error.user.notFound"));
    }
}
