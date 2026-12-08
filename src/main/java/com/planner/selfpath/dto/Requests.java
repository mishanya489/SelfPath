package com.planner.selfpath.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public final class Requests {

    private Requests() {
    }

    public record RegisterRequest(@NotBlank String username,
                                  @NotBlank @Email String email,
                                  @NotBlank @Size(min = 6) String password,
                                  String firstName,
                                  String lastName) {
    }

    public record GoalCreateRequest(@NotBlank String title,
                                    String description,
                                    String categoryName,
                                    LocalDate deadline) {
    }

    public record ProgressRequest(@Min(-100) @Max(100) int delta) {
    }

    public record HabitCreateRequest(@NotBlank String title,
                                     String description,
                                     String categoryName,
                                     @NotBlank String frequency) {
    }

    public record HabitCompletionRequest(LocalDate date, String note) {
    }

    public record JournalRequest(@NotNull LocalDate entryDate,
                                 String title,
                                 @NotBlank String content,
                                 @Min(1) @Max(10) Short moodScore) {
    }

    public record SkillCreateRequest(@NotBlank String name,
                                     String description,
                                     @Min(1) @Max(10) Integer targetLevel) {
    }

    public record SkillLevelRequest(@Min(1) @Max(10) int level) {
    }

    public record MaterialCreateRequest(@NotBlank String title,
                                        @NotBlank String type,
                                        String url) {
    }

    public record MaterialStatusRequest(@NotBlank String status,
                                        @Min(0) @Max(100) Integer progress) {
    }

    public record MoodRequest(@NotNull LocalDate entryDate,
                              @NotNull @Min(1) @Max(10) Short moodScore,
                              @Min(1) @Max(10) Short energyScore,
                              String note) {
    }

    public record ReminderCreateRequest(@NotBlank String title,
                                        @NotNull LocalTime remindAt,
                                        String daysOfWeek,
                                        Long habitId,
                                        Long goalId) {
    }
}
