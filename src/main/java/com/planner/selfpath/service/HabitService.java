package com.planner.selfpath.service;

import com.planner.selfpath.model.Habit;
import com.planner.selfpath.model.HabitLog;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.HabitLogRepository;
import com.planner.selfpath.repository.HabitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;

    public List<Habit> getUserHabits(Long userId) {
        return habitRepository.findByUserIdAndIsActiveTrue(userId);
    }

    @Transactional
    public Habit createHabit(User user, String title, String description, String frequency) {
        Habit habit = Habit.builder()
                .user(user)
                .title(title)
                .description(description)
                .frequency(frequency)
                .isActive(true)
                .build();
        return habitRepository.save(habit);
    }

    /**
     * Отметка выполнения привычки.
     * Использует уровень изоляции READ COMMITTED (по умолчанию).
     * Защита от дублей — уникальное ограничение (habit_id, log_date).
     */
    @Transactional
    public HabitLog markHabitCompleted(Long habitId, Long userId, LocalDate date, String note) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new IllegalArgumentException("Привычка не найдена"));

        // Проверяем, нет ли уже отметки за этот день
        return habitLogRepository.findByHabitIdAndLogDate(habitId, date)
                .orElseGet(() -> {
                    HabitLog log = HabitLog.builder()
                            .habit(habit)
                            .user(habit.getUser())
                            .logDate(date)
                            .completed(true)
                            .note(note)
                            .build();
                    return habitLogRepository.save(log);
                });
    }

    public List<HabitLog> getLogsForPeriod(Long userId, LocalDate from, LocalDate to) {
        return habitLogRepository.findByUserIdAndLogDateBetween(userId, from, to);
    }
}