package com.planner.selfpath.dto;

import java.time.LocalDate;
import java.util.List;

public final class Views {

    private Views() {
    }

    public record CategoryView(Long id, String name, String description, String color, String icon) {
    }

    public record GoalView(Long id, String title, String description, String categoryName,
                           String status, String statusLabel, int progress, LocalDate deadline) {
    }

    public record HabitView(Long id, String title, String description, String categoryName,
                            String frequency, String frequencyLabel, boolean active) {
    }

    public record HabitLogView(Long id, String habitTitle, String username, LocalDate logDate,
                               boolean completed, String note) {
    }

    public record JournalView(Long id, LocalDate entryDate, String title,
                              String content, Short moodScore) {
    }

    public record SkillView(Long id, String name, String description,
                            int currentLevel, Integer targetLevel) {
    }

    public record MaterialView(Long id, String title, String type, String typeLabel,
                               String status, String statusLabel, int progress, String url) {
    }

    public record MoodView(Long id, LocalDate entryDate, Short moodScore,
                           Short energyScore, String note) {
    }

    public record ReminderView(Long id, String title, String username, String habitTitle,
                               String goalTitle, String remindAt, String daysLabel, boolean active) {
    }

    public record NotificationView(Long id, String username, String message,
                                   String status, String createdAt) {
    }

    public record DashboardView(int activeGoals, int activeHabits, int logsThisWeek,
                                List<GoalView> goals, List<HabitView> habits,
                                List<HabitLogView> recentLogs, List<MoodView> recentMood,
                                List<ReminderView> reminders) {
    }
}
