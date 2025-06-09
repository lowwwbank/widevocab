ALTER TABLE word_audio
    ADD audio_data BYTEA;

ALTER TABLE word_audio
    DROP COLUMN base64_audio;