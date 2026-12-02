package com.planner.selfpath.service;

import com.planner.selfpath.dto.Views;
import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.HabitLog;
import com.planner.selfpath.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class HabitCompletionService {

    public static final int CONTRIBUTION_PER_HABIT = 5;

    private final HabitService habitService;
    private final GoalRepository goalRepository;
    private final GoalProgressService goalProgressService;

    @Transactional
    public Views.HabitLogView complete(Long habitId, Long userId, LocalDate date, String note) {
        LocalDate logDate = date == null ? LocalDate.now() : date;
        HabitLog log = habitService.markHabitCompleted(habitId, userId, logDate, note);

        for (Goal goal : goalRepository.findByHabitId(habitId)) {
            goalProgressService.changeProgressWithRetry(goal.getId(), CONTRIBUTION_PER_HABIT);
        }

        return new Views.HabitLogView(
                log.getId(),
                log.getHabit().getTitle(),
                log.getUser().getUsername(),
                log.getLogDate(),
                !Boolean.FALSE.equals(log.getCompleted()),
                log.getNote()
        );
    }
}
