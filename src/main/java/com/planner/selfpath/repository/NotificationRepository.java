package com.planner.selfpath.repository;

import com.planner.selfpath.model.NotificationEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface NotificationRepository extends JpaRepository<NotificationEvent, Long> {

    List<NotificationEvent> findByStatus(String status);

    List<NotificationEvent> findByUserUsernameOrderByCreatedAtDesc(String username);

    boolean existsByReminderIdAndScheduledFor(Long reminderId, LocalDate scheduledFor);
}
