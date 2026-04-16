ALTER TABLE dictionary_words
    ADD COLUMN word_set_id BIGINT REFERENCES word_set(id) ON DELETE SET NULL;

CREATE INDEX idx_dictionary_words_word_set ON dictionary_words (word_set_id);
