CREATE TABLE users (
                       id              BIGSERIAL PRIMARY KEY,
                       username        VARCHAR(50)  NOT NULL UNIQUE,
                       email           VARCHAR(100) NOT NULL UNIQUE,
                       password_hash   VARCHAR(255) NOT NULL,
                       first_name      VARCHAR(50),
                       last_name       VARCHAR(50),
                       avatar_url      VARCHAR(255),
                       created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       enabled         BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE categories (
                            id              BIGSERIAL PRIMARY KEY,
                            name            VARCHAR(50) NOT NULL UNIQUE,
                            description     VARCHAR(255),
                            color           VARCHAR(7),
                            icon            VARCHAR(50)
);

CREATE TABLE goals (
                       id              BIGSERIAL PRIMARY KEY,
                       user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                       category_id     BIGINT REFERENCES categories(id) ON DELETE SET NULL,
                       title           VARCHAR(150) NOT NULL,
                       description     TEXT,
                       deadline        DATE,
                       progress        INTEGER NOT NULL DEFAULT 0 CHECK (progress BETWEEN 0 AND 100),
                       status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                       created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                       updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE habits (
                        id              BIGSERIAL PRIMARY KEY,
                        user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        category_id     BIGINT REFERENCES categories(id) ON DELETE SET NULL,
                        title           VARCHAR(100) NOT NULL,
                        description     TEXT,
                        frequency       VARCHAR(20) NOT NULL DEFAULT 'DAILY',
                        target_days     INTEGER,
                        is_active       BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE habit_logs (
                            id              BIGSERIAL PRIMARY KEY,
                            habit_id        BIGINT NOT NULL REFERENCES habits(id) ON DELETE CASCADE,
                            user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                            log_date        DATE NOT NULL,
                            completed       BOOLEAN NOT NULL DEFAULT TRUE,
                            note            VARCHAR(500),
                            created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                            CONSTRAINT uq_habit_logs_habit_date UNIQUE (habit_id, log_date)
);

CREATE TABLE goal_habits (
                             goal_id         BIGINT NOT NULL REFERENCES goals(id) ON DELETE CASCADE,
                             habit_id        BIGINT NOT NULL REFERENCES habits(id) ON DELETE CASCADE,
                             contribution    INTEGER NOT NULL DEFAULT 5,
                             PRIMARY KEY (goal_id, habit_id)
);

CREATE TABLE journal_entries (
                                 id              BIGSERIAL PRIMARY KEY,
                                 user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                 entry_date      DATE NOT NULL,
                                 title           VARCHAR(150),
                                 content         TEXT NOT NULL,
                                 mood_score      SMALLINT CHECK (mood_score BETWEEN 1 AND 10),
                                 created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                 updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                 CONSTRAINT uq_journal_user_date UNIQUE (user_id, entry_date)
);

CREATE TABLE skills (
                        id              BIGSERIAL PRIMARY KEY,
                        user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                        name            VARCHAR(100) NOT NULL,
                        description     TEXT,
                        current_level   INTEGER NOT NULL DEFAULT 1 CHECK (current_level BETWEEN 1 AND 10),
                        target_level    INTEGER CHECK (target_level BETWEEN 1 AND 10),
                        created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                        updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE learning_materials (
                                    id              BIGSERIAL PRIMARY KEY,
                                    user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                                    title           VARCHAR(200) NOT NULL,
                                    type            VARCHAR(30) NOT NULL,
                                    url             VARCHAR(500),
                                    status          VARCHAR(20) NOT NULL DEFAULT 'PLANNED',
                                    progress        INTEGER DEFAULT 0 CHECK (progress BETWEEN 0 AND 100),
                                    notes           TEXT,
                                    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                                    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE mood_entries (
                              id              BIGSERIAL PRIMARY KEY,
                              user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                              entry_date      DATE NOT NULL,
                              mood_score      SMALLINT NOT NULL CHECK (mood_score BETWEEN 1 AND 10),
                              energy_score    SMALLINT CHECK (energy_score BETWEEN 1 AND 10),
                              note            VARCHAR(300),
                              created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                              CONSTRAINT uq_mood_user_date UNIQUE (user_id, entry_date)
);

CREATE TABLE reminders (
                           id              BIGSERIAL PRIMARY KEY,
                           user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                           habit_id        BIGINT REFERENCES habits(id) ON DELETE CASCADE,
                           goal_id         BIGINT REFERENCES goals(id) ON DELETE CASCADE,
                           title           VARCHAR(150) NOT NULL,
                           remind_at       TIME NOT NULL,
                           days_of_week    VARCHAR(20),
                           is_active       BOOLEAN NOT NULL DEFAULT TRUE,
                           created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE TABLE user_settings (
                               user_id                 BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
                               theme                   VARCHAR(20) DEFAULT 'LIGHT',
                               language                VARCHAR(10) DEFAULT 'ru',
                               notifications_enabled   BOOLEAN NOT NULL DEFAULT TRUE,
                               timezone                VARCHAR(50) DEFAULT 'Europe/Moscow',
                               updated_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_goals_user_id ON goals(user_id);
CREATE INDEX idx_habits_user_id ON habits(user_id);
CREATE INDEX idx_habit_logs_user_date ON habit_logs(user_id, log_date);
CREATE INDEX idx_habit_logs_habit_date ON habit_logs(habit_id, log_date);
CREATE INDEX idx_journal_user_date ON journal_entries(user_id, entry_date);
CREATE INDEX idx_mood_user_date ON mood_entries(user_id, entry_date);
CREATE INDEX idx_skills_user_id ON skills(user_id);
CREATE INDEX idx_learning_materials_user_id ON learning_materials(user_id);
CREATE INDEX idx_reminders_user_id ON reminders(user_id);