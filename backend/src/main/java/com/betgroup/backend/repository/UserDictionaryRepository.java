package com.betgroup.backend.repository;

import com.betgroup.backend.entities.UserDictionary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Репозиторий для работы со статистикой словаря пользователя.
 * Запись уникальна в рамках (user_id, study_language, native_language).
 */
@Repository
public interface UserDictionaryRepository extends JpaRepository<UserDictionary, Long> {

    /**
     * Находит запись статистики пользователя для заданной языковой пары.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional с записью или пустой
     */
    Optional<UserDictionary> findByUserIdAndStudyLanguageAndNativeLanguage(Long userId,
                                                                          String studyLanguage,
                                                                          String nativeLanguage);
}
