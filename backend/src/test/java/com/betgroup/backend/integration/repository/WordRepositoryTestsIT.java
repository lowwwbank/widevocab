package com.betgroup.backend.integration.repository;

import com.betgroup.backend.config.BaseDataJpaTest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserRepository;
import com.betgroup.backend.repository.WordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link WordRepository}.
 * Проверяют поведение UNIQUE-констрейнта словарных записей и работу с БД через Testcontainers.
 */
@DisplayName("WordRepository: интеграционные тесты")
class WordRepositoryTestsIT extends BaseDataJpaTest {

    @Autowired
    private WordRepository wordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AudioRepository audioRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();
        userRepository.deleteAll();
        testUser = createAndSaveUser();
    }

    /**
     * Проверяет, что после расширения UNIQUE на user_lang_word можно сохранить
     * два слова с одинаковым studyLangWord, но разными переводами.
     */
    @Test
    @DisplayName("save - один studyLangWord и разные переводы - сохраняет обе записи")
    @Transactional
    void saveTwoWordsWithSameStudyLangWordButDifferentTranslations() {
        wordRepository.saveAndFlush(createWord("cell", "клетка"));
        wordRepository.saveAndFlush(createWord("cell", "камера"));

        long total = wordRepository.countByLanguagePair(
                testUser.getId(), "en", "ru");

        assertThat(total).isEqualTo(2);
    }

    /**
     * Проверяет, что UNIQUE срабатывает при попытке сохранить дубль полной пары
     * (studyLangWord + userLangWord + языковая пара).
     */
    @Test
    @DisplayName("save - дубль studyLangWord и userLangWord - бросает DataIntegrityViolationException")
    @Transactional
    void saveDuplicateStudyLangWordAndUserLangWordThrows() {
        wordRepository.saveAndFlush(createWord("cell", "клетка"));

        assertThatThrownBy(() -> wordRepository.saveAndFlush(createWord("cell", "клетка")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private User createAndSaveUser() {
        User user = new User();
        user.setEmail("wordrepo_" + System.nanoTime() + "@test.com");
        user.setLogin("wordrepo_" + System.nanoTime());
        user.setPassword("encoded_password");
        user.setNativeLanguage("ru");
        user.setStudyLanguage("en");
        return userRepository.save(user);
    }

    private Word createWord(String studyLangWord, String userLangWord) {
        WordAudio audio = new WordAudio();
        audio.setAudioData(new byte[]{1, 2, 3});
        audio.setFormat("mp3");
        audio.setDuration(1.0);
        audio = audioRepository.save(audio);

        Word word = new Word();
        word.setUserId(testUser.getId());
        word.setStudyLangWord(studyLangWord);
        word.setUserLangWord(userLangWord);
        word.setStudyLanguage("en");
        word.setNativeLanguage("ru");
        word.setStatus(WordStatus.NEW);
        word.setRepeatCount(0);
        word.setCreatedAt(Instant.now());
        word.setWordAudio(audio);
        word.setExamples(new ArrayList<>());
        return word;
    }
}
