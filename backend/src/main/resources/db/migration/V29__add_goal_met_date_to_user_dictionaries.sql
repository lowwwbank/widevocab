-- Дата последнего выполнения дневного плана по языковой паре.
-- Обеспечивает идемпотентность начисления XP за закрытый дневной план —
-- +30 XP начисляется один раз в сутки на пару (user_id, study_language, native_language).

ALTER TABLE user_dictionaries ADD COLUMN goal_met_date DATE;
