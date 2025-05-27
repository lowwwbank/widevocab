ALTER TABLE word_examples
    ADD translation VARCHAR(255);

ALTER TABLE word_examples
    ALTER COLUMN translation SET NOT NULL;