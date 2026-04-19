CREATE TABLE word_set (
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR(255) NOT NULL,
    short_description VARCHAR(500) NOT NULL,
    full_description  TEXT,
    study_language    VARCHAR(5)   NOT NULL,
    native_language   VARCHAR(5)   NOT NULL,
    difficulty        VARCHAR(20)  NOT NULL,
    category          VARCHAR(50)  NOT NULL,
    word_count        INT          NOT NULL DEFAULT 0,
    image_url         VARCHAR(500),
    owner_id          BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX idx_word_set_languages ON word_set (study_language, native_language);
CREATE INDEX idx_word_set_owner ON word_set (owner_id);
