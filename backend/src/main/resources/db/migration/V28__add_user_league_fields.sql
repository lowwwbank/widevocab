-- Поля лидерборда у пользователя: all-time XP, текущая лига,
-- последняя лига, о переходе в которую пользователю уже показали уведомление.
-- Pending-уведомление derive-ится на уровне сервиса: current_league_id > last_seen_league_id.

ALTER TABLE users ADD COLUMN total_xp BIGINT NOT NULL DEFAULT 0;
ALTER TABLE users ADD COLUMN current_league_id BIGINT REFERENCES leagues(id);
ALTER TABLE users ADD COLUMN last_seen_league_id BIGINT REFERENCES leagues(id);

CREATE INDEX idx_users_current_league_id ON users (current_league_id);
