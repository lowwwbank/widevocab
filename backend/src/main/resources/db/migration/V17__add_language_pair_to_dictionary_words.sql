ALTER TABLE dictionary_words ADD COLUMN study_language VARCHAR(5) NOT NULL DEFAULT 'en';
ALTER TABLE dictionary_words ADD COLUMN native_language VARCHAR(5) NOT NULL DEFAULT 'ru';

ALTER TABLE dictionary_words DROP CONSTRAINT uc_dec474ddf2fd47f31d5923237;

ALTER TABLE dictionary_words
    ADD CONSTRAINT dictionary_words_user_word_study_native_key
    UNIQUE (user_id, study_lang_word, study_language, native_language);

CREATE INDEX idx_dictionary_words_user_lang_pair
    ON dictionary_words (user_id, study_language, native_language, status);
