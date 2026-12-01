package com.planner.selfpath.repository;

import com.planner.selfpath.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByUserIdAndIsActiveTrue(Long userId);

    List<Reminder> findByUserId(Long userId);

    List<Reminder> findAllByIsActiveTrue();
}
