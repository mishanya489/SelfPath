package com.planner.selfpath.service;

import com.planner.selfpath.model.Category;
import com.planner.selfpath.model.Habit;
import com.planner.selfpath.model.HabitLog;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.CategoryRepository;
import com.planner.selfpath.repository.HabitLogRepository;
import com.planner.selfpath.repository.HabitRepository;
import com.planner.selfpath.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HabitService {

    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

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

    /** Создание привычки с категорией по её названию (в Forms выбираем имя, не ID). */
    @Transactional
    public Habit createHabit(User user, String title, String description,
                             String categoryName, String frequency) {
        Category category = categoryName == null || categoryName.isBlank()
                ? null
                : categoryRepository.findByName(categoryName).orElse(null);
        return habitRepository.save(Habit.builder()
                .user(user)
                .category(category)
                .title(title)
                .description(description)
                .frequency(frequency == null || frequency.isBlank() ? "DAILY" : frequency)
                .isActive(true)
                .build());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public HabitLog markHabitCompleted(Long habitId, Long userId, LocalDate date, String note) {
        Habit habit = habitRepository.findById(habitId)
                .orElseThrow(() -> new IllegalArgumentException("Привычка не найдена"));

        if (habit.getUser() == null || !habit.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Привычка не принадлежит текущему пользователю");
        }

        return habitLogRepository.findByHabitIdAndLogDate(habitId, date)
                .orElseGet(() -> {
                    HabitLog log = HabitLog.builder()
                            .habit(habit)
                            .user(userRepository.findById(userId)
                                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден")))
                            .logDate(date)
                            .completed(true)
                            .note(note)
                            .build();
                    return habitLogRepository.save(log);
                });
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<HabitLog> getLogsForPeriod(Long userId, LocalDate from, LocalDate to) {
        return habitLogRepository.findByUserIdAndLogDateBetween(userId, from, to);
    }
}