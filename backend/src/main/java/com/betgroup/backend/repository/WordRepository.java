package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы со словами в словаре пользователя.
 */
@Transactional
public interface WordRepository extends JpaRepository<Word, Long> {

    /**
     * Возвращает список слов пользователя с пагинацией, сортировкой и фильтрацией по статусу.
     *
     * @param userId идентификатор пользователя
     * @param offset смещение от начала
     * @param limit  максимальное количество записей
     * @param sort   тип сортировки (newest, oldest, az, za)
     * @param status фильтр по статусу (может быть null)
     * @return список слов
     */
    @Query(value = """
    SELECT * FROM dictionary_words
    WHERE user_id = :userId
    AND study_language = :studyLanguage
    AND native_language = :nativeLanguage
    AND (:status IS NULL OR status = :status)
    ORDER BY
        CASE WHEN :sort = 'newest' THEN created_at END DESC,
        CASE WHEN :sort = 'oldest' THEN created_at END,
        CASE WHEN :sort = 'az' THEN study_lang_word END,
        CASE WHEN :sort = 'za' THEN study_lang_word END DESC,
        created_at DESC
    LIMIT :limit OFFSET :offset
    """, nativeQuery = true)
    List<Word> findByUserIdWithOffset(
            @Param("userId") Long userId,
            @Param("studyLanguage") String studyLanguage,
            @Param("nativeLanguage") String nativeLanguage,
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("sort") String sort,
            @Param("status") String status
    );

    /**
     * Считает количество слов пользователя с заданным статусом.
     *
     * @param userId идентификатор пользователя
     * @param status статус слова
     * @return количество слов
     */
    long countByUserIdAndStatus(Long userId, WordStatus status);

    /**
     * Считает количество слов пользователя с заданным статусом для языковой пары.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @param status         статус слова
     * @return количество слов
     */
    @Query("""
            SELECT COUNT(w) FROM Word w
            WHERE w.userId = :userId
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
              AND w.status = :status
            """)
    long countByLanguagePairAndStatus(@Param("userId") Long userId,
                                     @Param("studyLanguage") String studyLanguage,
                                     @Param("nativeLanguage") String nativeLanguage,
                                     @Param("status") WordStatus status);

    /**
     * Считает общее количество слов пользователя.
     *
     * @param userId идентификатор пользователя
     * @return количество слов
     */
    long countByUserId(Long userId);

    /**
     * Считает общее количество слов пользователя для языковой пары.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return количество слов
     */
    @Query("""
            SELECT COUNT(w) FROM Word w
            WHERE w.userId = :userId
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    long countByLanguagePair(@Param("userId") Long userId,
                             @Param("studyLanguage") String studyLanguage,
                             @Param("nativeLanguage") String nativeLanguage);

    /**
     * Находит слово по идентификатору пользователя и тексту на изучаемом языке (без учёта регистра).
     *
     * @param userId        идентификатор пользователя
     * @param studyLangword слово на изучаемом языке
     * @return Optional со словом или пустой
     */
    Optional<Word> findByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);

    /**
     * Находит слово по идентификатору пользователя, тексту на изучаемом языке и языковой паре.
     *
     * @param userId         идентификатор пользователя
     * @param studyLangWord  слово на изучаемом языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой
     */
    @Query("""
            SELECT w FROM Word w
            WHERE w.userId = :userId
              AND LOWER(w.studyLangWord) = LOWER(:studyLangWord)
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    Optional<Word> findStudyWord(@Param("userId") Long userId,
                                 @Param("studyLangWord") String studyLangWord,
                                 @Param("studyLanguage") String studyLanguage,
                                 @Param("nativeLanguage") String nativeLanguage);

    /**
     * Проверяет существование слова по идентификатору пользователя и тексту (без учёта регистра).
     *
     * @param userId        идентификатор пользователя
     * @param studyLangword слово на изучаемом языке
     * @return true если слово существует
     */
    boolean existsByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);

    /**
     * Удаляет слово по идентификатору пользователя и тексту на изучаемом языке.
     *
     * @param userId        идентификатор пользователя
     * @param studyLangword слово на изучаемом языке
     * @return Optional с удалённым словом или пустой
     */
    Optional<Word> deleteByUserIdAndStudyLangWord(Long userId, String studyLangword);

    /**
     * Находит слово по идентификатору пользователя и тексту на родном языке (без учёта регистра).
     *
     * @param userId       идентификатор пользователя
     * @param userLangWord слово на родном языке
     * @return Optional со словом или пустой
     */
    Optional<Word> findByUserIdAndUserLangWordIgnoreCase(Long userId, String userLangWord);

    /**
     * Находит слово по идентификатору пользователя, тексту на родном языке и языковой паре.
     *
     * @param userId         идентификатор пользователя
     * @param userLangWord   слово на родном языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой
     */
    @Query("""
            SELECT w FROM Word w
            WHERE w.userId = :userId
              AND LOWER(w.userLangWord) = LOWER(:userLangWord)
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    Optional<Word> findByTranslation(@Param("userId") Long userId,
                                     @Param("userLangWord") String userLangWord,
                                     @Param("studyLanguage") String studyLanguage,
                                     @Param("nativeLanguage") String nativeLanguage);

    /**
     * Удаляет все слова пользователя по его идентификатору.
     *
     * @param id идентификатор пользователя
     */
    void deleteAllById(Long id);

    /**
     * Находит слова с заданным статусом постранично.
     *
     * @param status   статус слова
     * @param pageable параметры пагинации
     * @return страница слов с указанным статусом
     */
    Page<Word> findAllByStatus(WordStatus status, Pageable pageable);

    /**
     * Находит все записи словаря пользователя по слову на изучаемом языке в рамках языковой пары.
     * После расширения UNIQUE на user_lang_word может вернуть несколько записей
     * (разные переводы одного studyLangWord).
     *
     * @param userId         идентификатор пользователя
     * @param studyLangWord  слово на изучаемом языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return список слов (возможно несколько с разными переводами)
     */
    @Query("""
            SELECT w FROM Word w
            WHERE w.userId = :userId
              AND LOWER(w.studyLangWord) = LOWER(:studyLangWord)
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    List<Word> findAllStudyWords(@Param("userId") Long userId,
                                 @Param("studyLangWord") String studyLangWord,
                                 @Param("studyLanguage") String studyLanguage,
                                 @Param("nativeLanguage") String nativeLanguage);

    /**
     * Находит запись словаря по полному ключу (userId + studyLangWord + userLangWord + языковая пара).
     *
     * @param userId         идентификатор пользователя
     * @param studyLangWord  слово на изучаемом языке
     * @param userLangWord   перевод слова на родном языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return Optional со словом или пустой
     */
    @Query("""
            SELECT w FROM Word w
            WHERE w.userId = :userId
              AND LOWER(w.studyLangWord) = LOWER(:studyLangWord)
              AND LOWER(w.userLangWord) = LOWER(:userLangWord)
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    Optional<Word> findExactMatch(@Param("userId") Long userId,
                                  @Param("studyLangWord") String studyLangWord,
                                  @Param("userLangWord") String userLangWord,
                                  @Param("studyLanguage") String studyLanguage,
                                  @Param("nativeLanguage") String nativeLanguage);
}
