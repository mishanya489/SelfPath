package com.planner.selfpath.repository;

import com.planner.selfpath.model.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    List<Goal> findByUserId(Long userId);

    List<Goal> findByUserIdAndStatus(Long userId, String status);

    @Query("select distinct g from Goal g join g.habits h where h.id = :habitId")
    List<Goal> findByHabitId(@Param("habitId") Long habitId);
}
