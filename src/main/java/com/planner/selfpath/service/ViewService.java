package com.planner.selfpath.service;

import com.planner.selfpath.dto.DictionaryLabels;
import com.planner.selfpath.dto.Views;
import com.planner.selfpath.model.Category;
import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.Habit;
import com.planner.selfpath.model.HabitLog;
import com.planner.selfpath.model.JournalEntry;
import com.planner.selfpath.model.LearningMaterial;
import com.planner.selfpath.model.MoodEntry;
import com.planner.selfpath.model.NotificationEvent;
import com.planner.selfpath.model.Reminder;
import com.planner.selfpath.model.Skill;
import com.planner.selfpath.repository.CategoryRepository;
import com.planner.selfpath.repository.GoalRepository;
import com.planner.selfpath.repository.HabitLogRepository;
import com.planner.selfpath.repository.HabitRepository;
import com.planner.selfpath.repository.JournalEntryRepository;
import com.planner.selfpath.repository.LearningMaterialRepository;
import com.planner.selfpath.repository.MoodEntryRepository;
import com.planner.selfpath.repository.NotificationRepository;
import com.planner.selfpath.repository.ReminderRepository;
import com.planner.selfpath.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ViewService {

    private final CategoryRepository categoryRepository;
    private final GoalRepository goalRepository;
    private final HabitRepository habitRepository;
    private final HabitLogRepository habitLogRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final LearningMaterialRepository learningMaterialRepository;
    private final MoodEntryRepository moodEntryRepository;
    private final ReminderRepository reminderRepository;
    private final SkillRepository skillRepository;
    private final NotificationRepository notificationRepository;

    public List<Views.CategoryView> categories() {
        return categoryRepository.findAll().stream()
                .map(c -> new Views.CategoryView(c.getId(), c.getName(), c.getDescription(),
                        c.getColor(), c.getIcon()))
                .toList();
    }

    public List<Views.GoalView> goals(Long userId) {
        return goalRepository.findByUserId(userId).stream().map(this::toGoalView).toList();
    }

    public List<Views.HabitView> habits(Long userId) {
        return habitRepository.findByUserId(userId).stream().map(this::toHabitView).toList();
    }

    public List<Views.HabitLogView> habitLogs(Long userId, LocalDate from, LocalDate to) {
        return habitLogRepository.findByUserIdAndLogDateBetween(userId, from, to).stream()
                .map(this::toLogView)
                .sorted(Comparator.comparing(Views.HabitLogView::logDate).reversed())
                .toList();
    }

    public List<Views.JournalView> journal(Long userId) {
        return journalEntryRepository.findByUserIdOrderByEntryDateDesc(userId).stream()
                .map(e -> new Views.JournalView(e.getId(), e.getEntryDate(), e.getTitle(),
                        e.getContent(), e.getMoodScore()))
                .toList();
    }

    public List<Views.SkillView> skills(Long userId) {
        return skillRepository.findByUserId(userId).stream().map(this::toSkillView).toList();
    }

    public List<Views.MaterialView> materials(Long userId) {
        return learningMaterialRepository.findByUserId(userId).stream()
                .map(m -> new Views.MaterialView(m.getId(), m.getTitle(), m.getType(),
                        DictionaryLabels.materialType(m.getType()), m.getStatus(),
                        DictionaryLabels.materialStatus(m.getStatus()),
                        m.getProgress() == null ? 0 : m.getProgress(), m.getUrl()))
                .toList();
    }

    public List<Views.MoodView> mood(Long userId, LocalDate from, LocalDate to) {
        return moodEntryRepository.findByUserIdAndEntryDateBetween(userId, from, to).stream()
                .map(e -> new Views.MoodView(e.getId(), e.getEntryDate(), e.getMoodScore(),
                        e.getEnergyScore(), e.getNote()))
                .sorted(Comparator.comparing(Views.MoodView::entryDate).reversed())
                .toList();
    }

    public List<Views.ReminderView> reminders(Long userId) {
        return reminderRepository.findByUserId(userId).stream().map(this::toReminderView).toList();
    }

    public List<Views.NotificationView> notifications(String username) {
        return notificationRepository.findByUserUsernameOrderByCreatedAtDesc(username).stream()
                .map(e -> new Views.NotificationView(e.getId(), e.getUser().getUsername(),
                        e.getMessage(), e.getStatus(), e.getCreatedAt().toString()))
                .toList();
    }

    public Views.DashboardView dashboard(Long userId) {
        LocalDate now = LocalDate.now();
        LocalDate weekAgo = now.minusDays(7);
        LocalDate monthAgo = now.minusDays(30);

        List<Views.GoalView> goals = goals(userId);
        List<Views.HabitView> habits = habits(userId);
        List<Views.HabitLogView> logs = habitLogs(userId, monthAgo, now);

        int activeGoals = goalRepository.findByUserIdAndStatus(userId, "ACTIVE").size();
        int activeHabits = (int) habits.stream().filter(Views.HabitView::active).count();
        int logsThisWeek = (int) logs.stream()
                .filter(l -> !l.logDate().isBefore(weekAgo)).count();

        return new Views.DashboardView(
                activeGoals,
                activeHabits,
                logsThisWeek,
                goals.stream().limit(5).toList(),
                habits.stream().limit(5).toList(),
                logs.stream().limit(10).toList(),
                mood(userId, monthAgo, now).stream().limit(10).toList(),
                reminders(userId).stream().limit(5).toList()
        );
    }

    private Views.GoalView toGoalView(Goal goal) {
        return new Views.GoalView(
                goal.getId(),
                goal.getTitle(),
                goal.getDescription(),
                categoryName(goal.getCategory()),
                goal.getStatus(),
                DictionaryLabels.goalStatus(goal.getStatus()),
                goal.getProgress() == null ? 0 : goal.getProgress(),
                goal.getDeadline()
        );
    }

    private Views.HabitView toHabitView(Habit habit) {
        return new Views.HabitView(
                habit.getId(),
                habit.getTitle(),
                habit.getDescription(),
                categoryName(habit.getCategory()),
                habit.getFrequency(),
                DictionaryLabels.frequency(habit.getFrequency()),
                !Boolean.FALSE.equals(habit.getIsActive())
        );
    }

    private Views.HabitLogView toLogView(HabitLog log) {
        return new Views.HabitLogView(
                log.getId(),
                log.getHabit() == null ? "—" : log.getHabit().getTitle(),
                log.getUser() == null ? "—" : log.getUser().getUsername(),
                log.getLogDate(),
                !Boolean.FALSE.equals(log.getCompleted()),
                log.getNote()
        );
    }

    private Views.ReminderView toReminderView(Reminder r) {
        return new Views.ReminderView(
                r.getId(),
                r.getTitle(),
                r.getUser() == null ? "—" : r.getUser().getUsername(),
                r.getHabit() == null ? "—" : r.getHabit().getTitle(),
                r.getGoal() == null ? "—" : r.getGoal().getTitle(),
                r.getRemindAt() == null ? "—" : r.getRemindAt().toString(),
                DictionaryLabels.daysOfWeek(r.getDaysOfWeek()),
                !Boolean.FALSE.equals(r.getIsActive())
        );
    }

    private Views.SkillView toSkillView(Skill skill) {
        return new Views.SkillView(
                skill.getId(),
                skill.getName(),
                skill.getDescription(),
                skill.getCurrentLevel() == null ? 1 : skill.getCurrentLevel(),
                skill.getTargetLevel()
        );
    }

    private String categoryName(Category category) {
        return category == null ? "Без категории" : category.getName();
    }
}
