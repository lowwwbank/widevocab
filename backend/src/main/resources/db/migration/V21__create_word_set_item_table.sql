CREATE TABLE word_set_item (
    id              BIGSERIAL PRIMARY KEY,
    word_set_id     BIGINT       NOT NULL REFERENCES word_set(id) ON DELETE CASCADE,
    study_lang_word VARCHAR(255) NOT NULL,
    user_lang_word  VARCHAR(255) NOT NULL,
    audio_id        BIGINT REFERENCES word_audio(id) ON DELETE SET NULL
);

CREATE INDEX idx_word_set_item_set ON word_set_item (word_set_id);
