ALTER TABLE dictionary_words
    ADD created_at TIMESTAMP WITHOUT TIME ZONE;

ALTER TABLE dictionary_words
    ALTER COLUMN created_at SET NOT NULL;