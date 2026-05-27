-- Переводим user_dictionaries на модель "одна запись на языковую пару".
-- Денормализованные счётчики total_in_dictionary и total_learned заменяем на derive
-- из dictionary_words (см. UserDictionaryStatsService). learned_words_today
-- сбрасывается лениво по last_reset_date при первом обращении в новый день.

ALTER TABLE user_dictionaries ADD COLUMN study_language VARCHAR(5);
ALTER TABLE user_dictionaries ADD COLUMN native_language VARCHAR(5);
ALTER TABLE user_dictionaries ADD COLUMN last_reset_date DATE;

UPDATE user_dictionaries ud
SET study_language = u.study_language,
    native_language = u.native_language
FROM users u
WHERE ud.user_id = u.id;

ALTER TABLE user_dictionaries ALTER COLUMN study_language SET NOT NULL;
ALTER TABLE user_dictionaries ALTER COLUMN native_language SET NOT NULL;

ALTER TABLE user_dictionaries DROP COLUMN total_in_dictionary;
ALTER TABLE user_dictionaries DROP COLUMN total_learned;

ALTER TABLE user_dictionaries DROP CONSTRAINT pk_user_dictionaries;
ALTER TABLE user_dictionaries DROP CONSTRAINT fk_user_dictionaries_on_user;

ALTER TABLE user_dictionaries ADD COLUMN id BIGSERIAL PRIMARY KEY;

ALTER TABLE user_dictionaries
    ADD CONSTRAINT user_dictionaries_user_pair_key
    UNIQUE (user_id, study_language, native_language);

ALTER TABLE user_dictionaries
    ADD CONSTRAINT fk_user_dictionaries_on_user
    FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;
