package com.planner.selfpath.service;

import com.planner.selfpath.model.Category;
import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.CategoryRepository;
import com.planner.selfpath.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final CategoryRepository categoryRepository;

    public List<Goal> getUserGoals(Long userId) {
        return goalRepository.findByUserId(userId);
    }

    @Transactional
    public Goal createGoal(User user, String title, String description) {
        Goal goal = Goal.builder()
                .user(user)
                .title(title)
                .description(description)
                .progress(0)
                .status("ACTIVE")
                .build();
        return goalRepository.save(goal);
    }

    /** Создание цели с читаемым названием категории вместо ID. */
    @Transactional
    public Goal createGoal(User user, String title, String description,
                           String categoryName, LocalDate deadline) {
        Category category = categoryName == null || categoryName.isBlank()
                ? null
                : categoryRepository.findByName(categoryName).orElse(null);
        return goalRepository.save(Goal.builder()
                .user(user)
                .category(category)
                .title(title)
                .description(description)
                .deadline(deadline)
                .progress(0)
                .status("ACTIVE")
                .build());
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Goal updateProgress(Long goalId, int delta) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new IllegalArgumentException("Цель не найдена"));

        int newProgress = Math.min(100, Math.max(0, goal.getProgress() + delta));
        goal.setProgress(newProgress);

        if (newProgress >= 100) {
            goal.setStatus("COMPLETED");
        }

        return goalRepository.save(goal);
    }
}