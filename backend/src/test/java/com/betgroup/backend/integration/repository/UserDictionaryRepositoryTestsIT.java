package com.betgroup.backend.integration.repository;

import com.betgroup.backend.config.BaseDataJpaTest;
import com.betgroup.backend.entities.User;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Интеграционные тесты для {@link UserDictionaryRepository}.
 * Проверяют скоуп записей по языковой паре, уникальность и каскадное удаление.
 */
@DisplayName("UserDictionaryRepository: интеграционные тесты")
class UserDictionaryRepositoryTestsIT extends BaseDataJpaTest {

    @Autowired
    private UserDictionaryRepository userDictionaryRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Проверяет, что для одного пользователя можно иметь несколько записей по разным языковым парам.
     */
    @Test
    @DisplayName("две разные языковые пары на одного пользователя — сохраняются независимо")
    @Transactional
    void savesMultipleEntriesForDifferentLanguagePairs() {
        User user = createAndSaveUser("pair1@example.com");

        UserDictionary en = dictFor(user.getId(), "en", "ru");
        UserDictionary es = dictFor(user.getId(), "es", "ru");
        userDictionaryRepository.save(en);
        userDictionaryRepository.save(es);

        Optional<UserDictionary> enFound = userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(user.getId(), "en", "ru");
        Optional<UserDictionary> esFound = userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(user.getId(), "es", "ru");

        assertThat(enFound).isPresent();
        assertThat(esFound).isPresent();
        assertThat(enFound.get().getId()).isNotEqualTo(esFound.get().getId());
    }

    /**
     * Проверяет уникальность записи по тройке (user_id, study_language, native_language).
     */
    @Test
    @DisplayName("дубликат (user_id, study, native) — выбрасывает DataIntegrityViolationException")
    @Transactional
    void duplicateLanguagePairThrowsDataIntegrityViolation() {
        User user = createAndSaveUser("pair2@example.com");

        userDictionaryRepository.saveAndFlush(dictFor(user.getId(), "en", "ru"));

        UserDictionary duplicate = dictFor(user.getId(), "en", "ru");
        assertThatThrownBy(() -> userDictionaryRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    /**
     * Проверяет, что findByUserIdAndStudyLanguageAndNativeLanguage возвращает empty для несуществующей пары.
     */
    @Test
    @DisplayName("нет записи для пары — findBy возвращает empty")
    @Transactional
    void returnsEmptyWhenPairNotFound() {
        User user = createAndSaveUser("pair3@example.com");

        Optional<UserDictionary> result = userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(user.getId(), "fr", "ru");

        assertThat(result).isEmpty();
    }

    /**
     * Проверяет каскадное удаление записей статистики при удалении пользователя.
     */
    @Test
    @DisplayName("удаление пользователя — каскадно удаляет все его записи статистики")
    @Transactional
    void cascadeDeletesOnUserDeletion() {
        User user = createAndSaveUser("pair4@example.com");

        userDictionaryRepository.save(dictFor(user.getId(), "en", "ru"));
        userDictionaryRepository.save(dictFor(user.getId(), "de", "ru"));
        userDictionaryRepository.flush();

        userRepository.delete(user);
        userRepository.flush();

        assertThat(userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(user.getId(), "en", "ru")).isEmpty();
        assertThat(userDictionaryRepository
                .findByUserIdAndStudyLanguageAndNativeLanguage(user.getId(), "de", "ru")).isEmpty();
    }

    private User createAndSaveUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setLogin("user" + System.nanoTime());
        user.setPassword("encoded");
        user.setNativeLanguage("ru");
        user.setStudyLanguage("en");
        return userRepository.saveAndFlush(user);
    }

    private UserDictionary dictFor(Long userId, String studyLang, String nativeLang) {
        UserDictionary dict = new UserDictionary();
        dict.setUserId(userId);
        dict.setStudyLanguage(studyLang);
        dict.setNativeLanguage(nativeLang);
        dict.setDailyWordGoal(5);
        dict.setLearnedWordsToday(0);
        dict.setLearningDays(0);
        dict.setAveragePacePerDay(0);
        return dict;
    }
}
