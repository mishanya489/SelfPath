package com.planner.selfpath.service;

import com.planner.selfpath.model.Reminder;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.GoalRepository;
import com.planner.selfpath.repository.HabitRepository;
import com.planner.selfpath.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final HabitRepository habitRepository;
    private final GoalRepository goalRepository;

    public List<Reminder> getActiveReminders(Long userId) {
        return reminderRepository.findByUserIdAndIsActiveTrue(userId);
    }

    @Transactional
    public Reminder create(User user, String title, LocalTime remindAt, String daysOfWeek) {
        Reminder reminder = Reminder.builder()
                .user(user)
                .title(title)
                .remindAt(remindAt)
                .daysOfWeek(daysOfWeek)
                .isActive(true)
                .build();
        return reminderRepository.save(reminder);
    }

    /** Напоминание может быть привязано к привычке или цели (в forms — названия, в БД — ID). */
    @Transactional
    public Reminder create(User user, String title, LocalTime remindAt,
                           String daysOfWeek, Long habitId, Long goalId) {
        return reminderRepository.save(Reminder.builder()
                .user(user)
                .title(title)
                .remindAt(remindAt)
                .daysOfWeek(daysOfWeek)
                .habit(habitId == null ? null : habitRepository.findById(habitId).orElse(null))
                .goal(goalId == null ? null : goalRepository.findById(goalId).orElse(null))
                .isActive(true)
                .build());
    }

    @Transactional
    public void deactivate(Long id) {
        Reminder reminder = reminderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Напоминание не найдено"));
        reminder.setIsActive(false);
        reminderRepository.save(reminder);
    }

    @Transactional
    public void delete(Long id) {
        reminderRepository.deleteById(id);
    }
}