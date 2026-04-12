ALTER TABLE dictionary_words ADD COLUMN study_language VARCHAR(5) NOT NULL DEFAULT 'en';
ALTER TABLE dictionary_words ADD COLUMN native_language VARCHAR(5) NOT NULL DEFAULT 'ru';

-- Проставляем native_language из профиля пользователя для существующих слов
UPDATE dictionary_words dw
SET native_language = u.native_language
FROM users u
WHERE dw.user_id = u.id;

ALTER TABLE dictionary_words DROP CONSTRAINT dictionary_words_user_id_study_lang_word_key;

ALTER TABLE dictionary_words
    ADD CONSTRAINT dictionary_words_user_word_study_native_key
    UNIQUE (user_id, study_lang_word, study_language, native_language);

CREATE INDEX idx_dictionary_words_user_lang_pair
    ON dictionary_words (user_id, study_language, native_language, status);
