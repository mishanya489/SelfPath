CREATE TABLE notification_events (
                                     id              BIGSERIAL PRIMARY KEY,
                                     user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                     reminder_id     BIGINT REFERENCES reminders(id) ON DELETE CASCADE,
                                     message         VARCHAR(300) NOT NULL,
                                     scheduled_for   DATE NOT NULL,
                                     status          VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                     created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                     processed_at    TIMESTAMP WITH TIME ZONE,
                                     CONSTRAINT uq_notification_reminder_date UNIQUE (reminder_id, scheduled_for)
);

CREATE INDEX idx_notification_status ON notification_events (status, created_at);
CREATE INDEX idx_notification_user ON notification_events (user_id, created_at DESC);
