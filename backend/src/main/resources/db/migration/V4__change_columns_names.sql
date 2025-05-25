ALTER TABLE dictionary_words
    ADD study_lang_word VARCHAR(255);

ALTER TABLE dictionary_words
    ADD user_lang_word VARCHAR(255);

ALTER TABLE dictionary_words
    ALTER COLUMN study_lang_word SET NOT NULL;

ALTER TABLE dictionary_words
    ALTER COLUMN user_lang_word SET NOT NULL;

ALTER TABLE dictionary_words
    ADD CONSTRAINT uc_dec474ddf2fd47f31d5923237 UNIQUE (user_id, study_lang_word);

ALTER TABLE dictionary_words
    DROP COLUMN lang_from;

ALTER TABLE dictionary_words
    DROP COLUMN lang_to;