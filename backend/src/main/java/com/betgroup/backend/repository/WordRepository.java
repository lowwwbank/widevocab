package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы со словами в словаре пользователя.
 */
@Transactional
@Repository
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
     * Считает количество первично выученных слов пользователя для языковой пары.
     * Первично выученные — это слова в статусе LEARNED или LEARNING
     * (LEARNING = слово уже выучено и находится в цикле интервального повторения).
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @return количество слов со статусом LEARNED или LEARNING
     */
    @Query("""
            SELECT COUNT(w) FROM Word w
            WHERE w.userId = :userId
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
              AND w.status IN (com.betgroup.backend.entities.WordStatus.LEARNED,
                               com.betgroup.backend.entities.WordStatus.LEARNING)
            """)
    long countLearnedByLanguagePair(@Param("userId") Long userId,
                                    @Param("studyLanguage") String studyLanguage,
                                    @Param("nativeLanguage") String nativeLanguage);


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
     * Возвращает все записи словаря пользователя с заданным переводом в рамках языковой пары.
     * Случай case-insensitive. Может вернуть несколько записей: например, если у пользователя
     * есть пары (fire, огонь) и (blaze, огонь) — обе попадут в результат.
     *
     * @param userId         идентификатор пользователя
     * @param userLangWord   слово на родном языке
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код родного языка
     * @return список найденных записей
     */
    @Query("""
            SELECT w FROM Word w
            WHERE w.userId = :userId
              AND LOWER(w.userLangWord) = LOWER(:userLangWord)
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
            """)
    List<Word> findAllByTranslation(@Param("userId") Long userId,
                                    @Param("userLangWord") String userLangWord,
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

    /**
     * Проверяет наличие хотя бы одного слова с указанным аудио.
     * Используется в {@code AudioCleanupService} для проверки,
     * можно ли удалить аудиозапись как осиротевшую.
     *
     * @param audioId идентификатор аудиозаписи
     * @return {@code true}, если хотя бы один Word ссылается на это аудио
     */
    boolean existsByWordAudioId(Long audioId);

    /**
     * Возвращает слова пользователя, добавленные из указанного набора.
     * Используется для удаления только тех слов, что пришли из набора,
     * без затрагивания вручную добавленных.
     *
     * @param userId    идентификатор пользователя
     * @param wordSetId идентификатор набора
     * @return список слов
     */
    List<Word> findByUserIdAndWordSetId(Long userId, Long wordSetId);

    /**
     * Возвращает подмножество {@code studyLangWords} (в lower case), которые уже есть
     * в словаре пользователя для указанной языковой пары. Используется для пометки
     * {@code isInDictionary} в деталях набора одним запросом, без N+1.
     *
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @param studyLangWords список слов в lower case
     * @return список найденных {@code study_lang_word} (приведённых к нижнему регистру)
     */
    @Query("""
            SELECT LOWER(w.studyLangWord) FROM Word w
            WHERE w.userId = :userId
              AND w.studyLanguage = :studyLanguage
              AND w.nativeLanguage = :nativeLanguage
              AND LOWER(w.studyLangWord) IN :studyLangWords
            """)
    List<String> findStudyLangWordsIntersecting(@Param("userId") Long userId,
                                                @Param("studyLanguage") String studyLanguage,
                                                @Param("nativeLanguage") String nativeLanguage,
                                                @Param("studyLangWords") List<String> studyLangWords);
}
