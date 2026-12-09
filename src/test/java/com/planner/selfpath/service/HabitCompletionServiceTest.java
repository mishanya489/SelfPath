package com.planner.selfpath.service;

import com.planner.selfpath.dto.Views;
import com.planner.selfpath.model.Goal;
import com.planner.selfpath.model.Habit;
import com.planner.selfpath.model.HabitLog;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.GoalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HabitCompletionServiceTest {

    @Mock
    private HabitService habitService;
    @Mock
    private GoalRepository goalRepository;
    @Mock
    private GoalProgressService goalProgressService;
    @InjectMocks
    private HabitCompletionService service;

    @Test
    void completeMarksHabitAndUpdatesLinkedGoals() {
        LocalDate date = LocalDate.of(2026, 11, 30);
        User user = User.builder().id(2L).username("mishanya").build();
        Habit habit = Habit.builder().id(1L).title("Чтение 20 минут").user(user).build();
        HabitLog log = HabitLog.builder()
                .id(3L).habit(habit).user(user).logDate(date).completed(true).build();
        Goal goal = Goal.builder().id(4L).title("Выучить Java").build();

        when(habitService.markHabitCompleted(1L, 2L, date, "норма")).thenReturn(log);
        when(goalRepository.findByHabitId(1L)).thenReturn(List.of(goal));

        Views.HabitLogView result = service.complete(1L, 2L, date, "норма");

        assertEquals("Чтение 20 минут", result.habitTitle());
        assertEquals("mishanya", result.username());
        verify(goalProgressService).changeProgressWithRetry(4L, HabitCompletionService.CONTRIBUTION_PER_HABIT);
    }
}
