ALTER TABLE dictionary_words DROP CONSTRAINT dictionary_words_user_word_study_native_key;

ALTER TABLE dictionary_words
    ADD CONSTRAINT dictionary_words_user_word_translation_lang_pair_key
    UNIQUE (user_id, study_lang_word, user_lang_word, study_language, native_language);
