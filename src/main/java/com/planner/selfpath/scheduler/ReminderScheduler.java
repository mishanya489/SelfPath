package com.planner.selfpath.scheduler;

import com.planner.selfpath.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);

    private final NotificationService notificationService;

    @Scheduled(
            initialDelayString = "${selfpath.reminder.scan-ms:60000}",
            fixedDelayString = "${selfpath.reminder.scan-ms:60000}"
    )
    public void scan() {
        try {
            int queued = notificationService.queueDueReminders();
            if (queued > 0) {
                log.info("В очередь добавлено напоминаний: {}", queued);
                notificationService.processPendingAsync();
            }
        } catch (Exception ex) {
            log.warn("Ошибка обработки напоминаний: {}", ex.getMessage());
        }
    }
}
