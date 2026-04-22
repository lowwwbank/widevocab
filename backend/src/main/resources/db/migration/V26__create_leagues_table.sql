-- Справочник лиг лидерборда.
-- Порядок через sort_order ASC. min_total_xp — порог вступления по all-time XP.

CREATE TABLE leagues (
    id BIGSERIAL PRIMARY KEY,
    name_key VARCHAR(64) NOT NULL UNIQUE,
    min_total_xp BIGINT NOT NULL,
    color VARCHAR(16) NOT NULL,
    icon VARCHAR(16) NOT NULL,
    sort_order INTEGER NOT NULL
);

CREATE INDEX idx_leagues_min_total_xp ON leagues (min_total_xp);

INSERT INTO leagues (id, name_key, min_total_xp, color, icon, sort_order) VALUES
    (1, 'league.bronze',   0,     '#CD7F32', '🥉', 1),
    (2, 'league.silver',   500,   '#C0C0C0', '🥈', 2),
    (3, 'league.gold',     2000,  '#FFD700', '🥇', 3),
    (4, 'league.platinum', 5000,  '#5EC4DC', '🔷', 4),
    (5, 'league.master',   25000, '#9C27B0', '🏆', 5),
    (6, 'league.legend',   50000, '#F96443', '👑', 6);

SELECT setval('leagues_id_seq', 6);
