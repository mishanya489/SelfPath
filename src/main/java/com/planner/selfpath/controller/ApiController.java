package com.planner.selfpath.controller;

import com.planner.selfpath.dto.DictionaryLabels;
import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.dto.Views;
import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.Habit;
import com.planner.selfpath.model.JournalEntry;
import com.planner.selfpath.model.LearningMaterial;
import com.planner.selfpath.model.MoodEntry;
import com.planner.selfpath.model.Skill;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.UserRepository;
import com.planner.selfpath.service.GoalProgressService;
import com.planner.selfpath.service.GoalService;
import com.planner.selfpath.service.HabitCompletionService;
import com.planner.selfpath.service.HabitService;
import com.planner.selfpath.service.JournalService;
import com.planner.selfpath.service.LearningMaterialService;
import com.planner.selfpath.service.MoodService;
import com.planner.selfpath.service.ReminderService;
import com.planner.selfpath.service.SkillService;
import com.planner.selfpath.service.UserService;
import com.planner.selfpath.service.ViewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiController {

    private final UserRepository userRepository;
    private final ViewService viewService;
    private final GoalService goalService;
    private final GoalProgressService goalProgressService;
    private final HabitService habitService;
    private final HabitCompletionService habitCompletionService;
    private final JournalService journalService;
    private final SkillService skillService;
    private final LearningMaterialService materialService;
    private final MoodService moodService;
    private final ReminderService reminderService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody Requests.RegisterRequest request) {
        User user = userService.register(request.username(), request.email(), request.password(),
                request.firstName(), request.lastName());
        return ResponseEntity.status(201).body(Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail()
        ));
    }

    @GetMapping("/me")
    public Map<String, Object> me(Authentication auth) {
        User user = currentUser(auth);
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail()
        );
    }

    @GetMapping("/dashboard")
    public Views.DashboardView dashboard(Authentication auth) {
        return viewService.dashboard(currentUser(auth).getId());
    }

    @GetMapping("/categories")
    public List<Views.CategoryView> categories() {
        return viewService.categories();
    }

    @GetMapping("/goals")
    public List<Views.GoalView> goals(Authentication auth) {
        return viewService.goals(currentUser(auth).getId());
    }

    @PostMapping("/goals")
    public ResponseEntity<Views.GoalView> createGoal(Authentication auth,
                                                     @Valid @RequestBody Requests.GoalCreateRequest request) {
        Goal goal = goalService.createGoal(currentUser(auth), request.title(), request.description(),
                request.categoryName(), request.deadline());
        return ResponseEntity.status(201).body(new Views.GoalView(
                goal.getId(), goal.getTitle(), goal.getDescription(),
                goal.getCategory() == null ? "Без категории" : goal.getCategory().getName(),
                goal.getStatus(), DictionaryLabels.goalStatus(goal.getStatus()),
                goal.getProgress(), goal.getDeadline()));
    }

    @PostMapping("/goals/{id}/progress")
    public Map<String, Object> changeProgress(@PathVariable Long id,
                                              @Valid @RequestBody Requests.ProgressRequest request) {
        int progress = goalProgressService.changeProgressWithRetry(id, request.delta());
        return Map.of("goalId", id, "progress", progress);
    }

    @GetMapping("/habits")
    public List<Views.HabitView> habits(Authentication auth) {
        return viewService.habits(currentUser(auth).getId());
    }

    @PostMapping("/habits")
    public ResponseEntity<Views.HabitView> createHabit(Authentication auth,
                                                       @Valid @RequestBody Requests.HabitCreateRequest request) {
        Habit habit = habitService.createHabit(currentUser(auth), request.title(), request.description(),
                request.categoryName(), request.frequency());
        return ResponseEntity.status(201).body(new Views.HabitView(
                habit.getId(), habit.getTitle(), habit.getDescription(),
                habit.getCategory() == null ? "Без категории" : habit.getCategory().getName(),
                habit.getFrequency(), DictionaryLabels.frequency(habit.getFrequency()),
                !Boolean.FALSE.equals(habit.getIsActive())));
    }

    @PostMapping("/habits/{id}/completion")
    public Views.HabitLogView completeHabit(Authentication auth,
                                            @PathVariable Long id,
                                            @RequestBody(required = false) Requests.HabitCompletionRequest request) {
        LocalDate date = request == null || request.date() == null ? LocalDate.now() : request.date();
        String note = request == null ? null : request.note();
        return habitCompletionService.complete(id, currentUser(auth).getId(), date, note);
    }

    @GetMapping("/habit-logs")
    public List<Views.HabitLogView> habitLogs(Authentication auth,
                                              @RequestParam(required = false) LocalDate from,
                                              @RequestParam(required = false) LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        return viewService.habitLogs(currentUser(auth).getId(), start, end);
    }

    @GetMapping("/journal")
    public List<Views.JournalView> journal(Authentication auth) {
        return viewService.journal(currentUser(auth).getId());
    }

    @PostMapping("/journal")
    public ResponseEntity<Views.JournalView> saveJournal(Authentication auth,
                                                         @Valid @RequestBody Requests.JournalRequest request) {
        JournalEntry entry = journalService.createOrUpdate(currentUser(auth), request.entryDate(),
                request.title(), request.content(), request.moodScore());
        return ResponseEntity.status(201).body(new Views.JournalView(
                entry.getId(), entry.getEntryDate(), entry.getTitle(), entry.getContent(), entry.getMoodScore()));
    }

    @GetMapping("/skills")
    public List<Views.SkillView> skills(Authentication auth) {
        return viewService.skills(currentUser(auth).getId());
    }

    @PostMapping("/skills")
    public ResponseEntity<Views.SkillView> createSkill(Authentication auth,
                                                       @Valid @RequestBody Requests.SkillCreateRequest request) {
        Skill skill = skillService.create(currentUser(auth), request.name(),
                request.description(), request.targetLevel());
        return ResponseEntity.status(201).body(new Views.SkillView(
                skill.getId(), skill.getName(), skill.getDescription(),
                skill.getCurrentLevel(), skill.getTargetLevel()));
    }

    @PatchMapping("/skills/{id}/level")
    public Views.SkillView updateSkillLevel(@PathVariable Long id,
                                            @Valid @RequestBody Requests.SkillLevelRequest request) {
        Skill skill = skillService.updateLevel(id, request.level());
        return new Views.SkillView(skill.getId(), skill.getName(), skill.getDescription(),
                skill.getCurrentLevel(), skill.getTargetLevel());
    }

    @GetMapping("/materials")
    public List<Views.MaterialView> materials(Authentication auth) {
        return viewService.materials(currentUser(auth).getId());
    }

    @PostMapping("/materials")
    public ResponseEntity<Views.MaterialView> createMaterial(Authentication auth,
                                                             @Valid @RequestBody Requests.MaterialCreateRequest request) {
        LearningMaterial material = materialService.create(currentUser(auth), request.title(),
                request.type(), request.url());
        return ResponseEntity.status(201).body(new Views.MaterialView(
                material.getId(), material.getTitle(), material.getType(),
                DictionaryLabels.materialType(material.getType()), material.getStatus(),
                DictionaryLabels.materialStatus(material.getStatus()),
                material.getProgress(), material.getUrl()));
    }

    @PatchMapping("/materials/{id}/status")
    public Views.MaterialView updateMaterialStatus(@PathVariable Long id,
                                                   @Valid @RequestBody Requests.MaterialStatusRequest request) {
        LearningMaterial material = materialService.updateStatus(id, request.status(), request.progress());
        return new Views.MaterialView(
                material.getId(), material.getTitle(), material.getType(),
                DictionaryLabels.materialType(material.getType()), material.getStatus(),
                DictionaryLabels.materialStatus(material.getStatus()),
                material.getProgress(), material.getUrl());
    }

    @GetMapping("/mood")
    public List<Views.MoodView> mood(Authentication auth,
                                     @RequestParam(required = false) LocalDate from,
                                     @RequestParam(required = false) LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        return viewService.mood(currentUser(auth).getId(), start, end);
    }

    @PostMapping("/mood")
    public ResponseEntity<Views.MoodView> saveMood(Authentication auth,
                                                   @Valid @RequestBody Requests.MoodRequest request) {
        MoodEntry entry = moodService.save(currentUser(auth), request.entryDate(),
                request.moodScore(), request.energyScore(), request.note());
        return ResponseEntity.status(201).body(new Views.MoodView(
                entry.getId(), entry.getEntryDate(), entry.getMoodScore(),
                entry.getEnergyScore(), entry.getNote()));
    }

    @GetMapping("/reminders")
    public List<Views.ReminderView> reminders(Authentication auth) {
        return viewService.reminders(currentUser(auth).getId());
    }

    @PostMapping("/reminders")
    public ResponseEntity<Views.ReminderView> createReminder(Authentication auth,
                                                             @Valid @RequestBody Requests.ReminderCreateRequest request) {
        var reminder = reminderService.create(currentUser(auth), request.title(), request.remindAt(),
                request.daysOfWeek(), request.habitId(), request.goalId());
        return ResponseEntity.status(201).body(viewService.reminders(currentUser(auth).getId()).stream()
                .filter(r -> r.id().equals(reminder.getId()))
                .findFirst()
                .orElseThrow());
    }

    @DeleteMapping("/reminders/{id}")
    public ResponseEntity<Void> deleteReminder(@PathVariable Long id) {
        reminderService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/notifications")
    public List<Views.NotificationView> notifications(Authentication auth) {
        return viewService.notifications(currentUser(auth).getUsername());
    }

    private User currentUser(Authentication auth) {
        return userRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден: " + auth.getName()));
    }
}
