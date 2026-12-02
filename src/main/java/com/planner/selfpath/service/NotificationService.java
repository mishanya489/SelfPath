package com.planner.selfpath.service;

import com.planner.selfpath.model.NotificationEvent;
import com.planner.selfpath.model.Reminder;
import com.planner.selfpath.repository.NotificationRepository;
import com.planner.selfpath.repository.ReminderRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final ReminderRepository reminderRepository;

    @Transactional
    public int queueDueReminders() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        int currentMinute = now.getHour() * 60 + now.getMinute();
        String todayCode = String.valueOf(today.getDayOfWeek().getValue());
        int created = 0;

        for (Reminder reminder : reminderRepository.findAllByIsActiveTrue()) {
            if (Boolean.FALSE.equals(reminder.getIsActive())) {
                continue;
            }
            String days = reminder.getDaysOfWeek();
            if (days != null && !days.isBlank() && !containsDay(days, todayCode)) {
                continue;
            }
            LocalTime remindAt = reminder.getRemindAt();
            if (remindAt == null) {
                continue;
            }
            int reminderMinute = remindAt.getHour() * 60 + remindAt.getMinute();
            if (Math.abs(currentMinute - reminderMinute) > 2) {
                continue;
            }
            if (notificationRepository.existsByReminderIdAndScheduledFor(reminder.getId(), today)) {
                continue;
            }

            notificationRepository.save(NotificationEvent.builder()
                    .user(reminder.getUser())
                    .reminder(reminder)
                    .message("Напоминание: " + reminder.getTitle())
                    .scheduledFor(today)
                    .status("PENDING")
                    .build());
            created++;
        }
        return created;
    }

    @Async("notificationExecutor")
    @Transactional
    public CompletableFuture<Integer> processPendingAsync() {
        List<NotificationEvent> pending = notificationRepository.findByStatus("PENDING");
        for (NotificationEvent event : pending) {
            event.setStatus("SENT");
            event.setProcessedAt(OffsetDateTime.now());
        }
        notificationRepository.saveAll(pending);
        if (!pending.isEmpty()) {
            log.info("Обработано уведомлений: {}", pending.size());
        }
        return CompletableFuture.completedFuture(pending.size());
    }

    private boolean containsDay(String daysOfWeek, String dayCode) {
        for (String part : daysOfWeek.split(",")) {
            if (dayCode.equals(part.trim())) {
                return true;
            }
        }
        return false;
    }
}
