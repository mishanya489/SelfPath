package com.planner.selfpath.service;

import com.planner.selfpath.model.Goal;
import com.planner.selfpath.repository.GoalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class GoalProgressService {

    private static final Logger log = LoggerFactory.getLogger(GoalProgressService.class);
    private static final int MAX_ATTEMPTS = 3;

    private final GoalRepository goalRepository;
    private final TransactionTemplate serializableTransactionTemplate;

    public GoalProgressService(GoalRepository goalRepository,
                               @Qualifier("serializableTransactionTemplate")
                               TransactionTemplate serializableTransactionTemplate) {
        this.goalRepository = goalRepository;
        this.serializableTransactionTemplate = serializableTransactionTemplate;
    }

    public int changeProgressWithRetry(Long goalId, int delta) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                Integer progress = serializableTransactionTemplate.execute(status -> {
                    Goal goal = goalRepository.findById(goalId)
                            .orElseThrow(() -> new IllegalArgumentException("Цель не найдена: " + goalId));
                    int current = goal.getProgress() == null ? 0 : goal.getProgress();
                    int next = Math.min(100, Math.max(0, current + delta));
                    goal.setProgress(next);
                    if (next >= 100) {
                        goal.setStatus("COMPLETED");
                    }
                    return goalRepository.saveAndFlush(goal).getProgress();
                });
                return progress == null ? 0 : progress;
            } catch (PessimisticLockingFailureException | OptimisticLockingFailureException ex) {
                if (attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                log.warn("Конфликт при пересчёте прогресса цели {}, попытка {}/{}",
                        goalId, attempt, MAX_ATTEMPTS);
            }
        }
        throw new IllegalStateException("Не удалось пересчитать прогресс цели " + goalId);
    }
}
