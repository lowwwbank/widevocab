-- Защита от коллизии native==study на уровне БД.
-- Сначала чиним существующие строки: при равенстве native_language=study_language
-- подменяем study на противоположный из пары ru/en.

UPDATE users
SET study_language = CASE WHEN native_language = 'ru' THEN 'en' ELSE 'ru' END
WHERE native_language = study_language;

ALTER TABLE users
ADD CONSTRAINT users_native_neq_study
CHECK (native_language IS NULL OR study_language IS NULL OR native_language <> study_language);
