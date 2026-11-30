package com.planner.selfpath.service;

import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.GoalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;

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