CREATE TABLE user_word_set (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    word_set_id BIGINT    NOT NULL REFERENCES word_set(id) ON DELETE CASCADE,
    added_at    TIMESTAMP NOT NULL DEFAULT now(),
    UNIQUE (user_id, word_set_id)
);

CREATE INDEX idx_user_word_set_user ON user_word_set (user_id);
CREATE INDEX idx_user_word_set_set ON user_word_set (word_set_id);
