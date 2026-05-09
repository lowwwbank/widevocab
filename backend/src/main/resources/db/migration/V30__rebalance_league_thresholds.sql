-- Ребаланс порогов вступления в лиги.
-- Bronze=0 (без изменений), Silver=800, Gold=2500, Platinum=6500,
-- Master=15000, Legend=35000.
-- После UPDATE пересчитываем current_league_id у всех пользователей по новым
-- порогам и синхронизируем last_seen_league_id, чтобы при последующих recordXp
-- LeagueUpModal не показывалась повторно для тех, кого опустили.

UPDATE leagues SET min_total_xp = 800   WHERE id = 2;
UPDATE leagues SET min_total_xp = 2500  WHERE id = 3;
UPDATE leagues SET min_total_xp = 6500  WHERE id = 4;
UPDATE leagues SET min_total_xp = 15000 WHERE id = 5;
UPDATE leagues SET min_total_xp = 35000 WHERE id = 6;

UPDATE users u SET current_league_id = (
    SELECT id FROM leagues
    WHERE min_total_xp <= u.total_xp
    ORDER BY min_total_xp DESC
    LIMIT 1
);

UPDATE users
SET last_seen_league_id = current_league_id
WHERE last_seen_league_id IS NULL
   OR (SELECT sort_order FROM leagues WHERE id = current_league_id) <
      (SELECT sort_order FROM leagues WHERE id = last_seen_league_id);
