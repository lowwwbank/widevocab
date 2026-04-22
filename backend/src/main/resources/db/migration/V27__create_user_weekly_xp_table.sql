-- Недельный XP пользователей. Одна запись на пару (user_id, week_start).
-- league_id и final_rank NULL для актуальной недели, заполняются при rollover
-- на прошлую неделю в понедельник 00:00 UTC через LeaderboardScheduler.
-- Индекс для чтения топ-10 и окна вокруг пользователя в рамках лиги.

CREATE TABLE user_weekly_xp (
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    week_start DATE NOT NULL,
    xp INTEGER NOT NULL DEFAULT 0,
    league_id BIGINT REFERENCES leagues(id),
    final_rank INTEGER,
    PRIMARY KEY (user_id, week_start)
);

CREATE INDEX idx_user_weekly_xp_week_xp ON user_weekly_xp (week_start, xp DESC, user_id);
