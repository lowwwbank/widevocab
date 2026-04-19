package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.PaginationInfo;
import com.betgroup.backend.dtos.wordset.WordSetAddResponse;
import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse.WordSetItemDto;
import com.betgroup.backend.dtos.wordset.WordSetListResponse;
import com.betgroup.backend.dtos.wordset.WordSetListResponse.WordSetSummary;
import com.betgroup.backend.dtos.wordset.WordSetRemoveResponse;
import com.betgroup.backend.entities.Category;
import com.betgroup.backend.entities.Difficulty;
import com.betgroup.backend.entities.UserWordSet;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.UnsupportedCategoryException;
import com.betgroup.backend.exception_handling.WordSetAlreadyAddedException;
import com.betgroup.backend.exception_handling.WordSetNotAddedException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.mapper.WordSetMapper;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Сервис пользовательских операций с наборами слов.
 * Список, детали, добавление в словарь и удаление из словаря.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordSetService {
    private final WordSetRepository wordSetRepository;
    private final WordSetItemRepository wordSetItemRepository;
    private final UserWordSetRepository userWordSetRepository;
    private final WordRepository wordRepository;
    private final StudySessionService studySessionService;
    private final UserDictionaryStatsService userDictionaryStatsService;
    private final AudioCleanupService audioCleanupService;
    private final WordSetMapper wordSetMapper;

    /**
     * Возвращает каталог глобальных наборов для языковой пары пользователя.
     * Поддерживает множественные значения фильтров: несколько сложностей и/или категорий
     * объединяются через OR внутри одного поля и AND между полями.
     *
     * @param userDetails  данные текущего пользователя
     * @param difficulties список строковых кодов сложности; null/пустой/все невалидные — фильтр не применяется
     * @param categories   список категорий; null/пустой — фильтр не применяется; пустые строки отбрасываются
     * @param page         номер страницы (с 0)
     * @param size         размер страницы
     * @return список наборов с метаданными пагинации и флагом isAdded
     */
    @Transactional(readOnly = true)
    public WordSetListResponse getWordSets(CustomUserDetails userDetails, List<String> difficulties,
                                           List<String> categories, int page, int size) {
        Long userId = userDetails.getUserId();

        List<Difficulty> difficultyFilter = parseDifficulties(difficulties);
        List<Category> categoryFilter = parseCategories(categories);

        log.debug("Каталог наборов для пользователя id: {}, difficulties: {}, categories: {}",
                userId, difficultyFilter, categoryFilter);

        Page<WordSet> wordSetsPage = wordSetRepository.findGlobalSets(
                userDetails.getStudyLanguage(),
                userDetails.getNativeLanguage(),
                difficultyFilter.isEmpty() ? null : difficultyFilter,
                categoryFilter.isEmpty() ? null : categoryFilter,
                PageRequest.of(page, size));

        Set<Long> addedIds = userWordSetRepository.findByUserId(userId).stream()
                .map(UserWordSet::getWordSetId)
                .collect(Collectors.toSet());

        List<WordSetSummary> sets = wordSetsPage.getContent().stream()
                .map(wordSet -> wordSetMapper.toSummary(wordSet, addedIds.contains(wordSet.getId())))
                .toList();

        return new WordSetListResponse(sets, PaginationInfo.from(wordSetsPage));
    }

    /**
     * Возвращает детальную информацию о наборе с флагом isInDictionary на каждом слове.
     *
     * @param userDetails данные текущего пользователя
     * @param wordSetId   идентификатор набора
     * @return детали набора
     * @throws WordSetNotFoundException если набор не найден
     */
    @Transactional(readOnly = true)
    public WordSetDetailsResponse getWordSetDetails(CustomUserDetails userDetails, Long wordSetId) {
        WordSet wordSet = wordSetRepository.findById(wordSetId)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + wordSetId));

        Long userId = userDetails.getUserId();
        boolean isAdded = userWordSetRepository.existsByUserIdAndWordSetId(userId, wordSetId);

        List<WordSetItem> items = wordSetItemRepository.findByWordSetId(wordSetId);

        List<String> lowerCased = items.stream()
                .map(item -> item.getStudyLangWord().toLowerCase())
                .toList();

        Set<String> intersecting = lowerCased.isEmpty()
                ? Set.of()
                : new HashSet<>(wordRepository.findStudyLangWordsIntersecting(
                userId, userDetails.getStudyLanguage(), userDetails.getNativeLanguage(), lowerCased));

        List<WordSetItemDto> words = items.stream()
                .map(item -> wordSetMapper.toItemDto(item,
                        intersecting.contains(item.getStudyLangWord().toLowerCase())))
                .toList();

        return wordSetMapper.toDetails(wordSet, words, isAdded);
    }

    /**
     * Добавляет набор в словарь пользователя. Слова, уже имеющиеся в словаре,
     * пропускаются (перевод пользователя сохраняется).
     *
     * @param userDetails данные текущего пользователя
     * @param wordSetId   идентификатор набора
     * @return результат с количеством добавленных и пропущенных слов
     * @throws WordSetNotFoundException     если набор не найден
     * @throws WordSetAlreadyAddedException если набор уже добавлен
     */
    @Transactional
    public WordSetAddResponse addSetToDictionary(CustomUserDetails userDetails, Long wordSetId) {
        wordSetRepository.findById(wordSetId)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + wordSetId));

        Long userId = userDetails.getUserId();
        if (userWordSetRepository.existsByUserIdAndWordSetId(userId, wordSetId)) {
            throw new WordSetAlreadyAddedException("userId=" + userId + ", wordSetId=" + wordSetId);
        }

        String studyLanguage = userDetails.getStudyLanguage();
        String nativeLanguage = userDetails.getNativeLanguage();

        List<WordSetItem> items = wordSetItemRepository.findByWordSetId(wordSetId);
        int addedCount = 0;
        int skippedDuplicates = 0;

        for (WordSetItem item : items) {
            Optional<Word> existing = wordRepository.findStudyWord(
                    userId, item.getStudyLangWord(), studyLanguage, nativeLanguage);

            if (existing.isPresent()) {
                skippedDuplicates++;
                continue;
            }

            Word word = wordSetMapper.toDictionaryWord(item, userId, studyLanguage, nativeLanguage, wordSetId);
            wordRepository.save(word);
            userDictionaryStatsService.addNewWord(userId);
            addedCount++;
        }

        UserWordSet link = new UserWordSet();
        link.setUserId(userId);
        link.setWordSetId(wordSetId);
        link.setAddedAt(Instant.now());
        userWordSetRepository.save(link);

        log.info("Набор id: {} добавлен пользователю id: {}, добавлено: {}, пропущено: {}",
                wordSetId, userId, addedCount, skippedDuplicates);

        return new WordSetAddResponse(true, addedCount, skippedDuplicates);
    }

    /**
     * Удаляет из словаря пользователя слова, добавленные из указанного набора.
     * Вручную добавленные слова не затрагиваются. Если слова из набора есть
     * в активной учебной сессии — сессия сбрасывается.
     *
     * @param userDetails данные текущего пользователя
     * @param wordSetId   идентификатор набора
     * @return результат с количеством удалённых слов
     * @throws WordSetNotFoundException если набор не найден
     * @throws WordSetNotAddedException если набор не был добавлен пользователем
     */
    @Transactional
    public WordSetRemoveResponse removeSetFromDictionary(CustomUserDetails userDetails, Long wordSetId) {
        wordSetRepository.findById(wordSetId)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + wordSetId));

        Long userId = userDetails.getUserId();
        UserWordSet link = userWordSetRepository.findByUserIdAndWordSetId(userId, wordSetId)
                .orElseThrow(() -> new WordSetNotAddedException(
                        "userId=" + userId + ", wordSetId=" + wordSetId));

        List<Word> words = wordRepository.findByUserIdAndWordSetId(userId, wordSetId);

        resetSessionIfOverlaps(userId, words);

        int removedCount = 0;
        for (Word word : words) {
            Long audioId = word.getWordAudio() != null ? word.getWordAudio().getId() : null;
            WordStatus status = word.getStatus();
            wordRepository.delete(word);
            userDictionaryStatsService.removeWord(userId, status);
            removedCount++;
            if (audioId != null) {
                audioCleanupService.deleteIfOrphaned(audioId);
            }
        }

        userWordSetRepository.delete(link);

        log.info("Набор id: {} удалён у пользователя id: {}, удалено слов: {}",
                wordSetId, userId, removedCount);

        return new WordSetRemoveResponse(true, removedCount);
    }

    /**
     * Если в активной сессии пользователя есть слова из удаляемого набора — сбрасывает сессию.
     *
     * @param userId   идентификатор пользователя
     * @param setWords слова набора, подлежащие удалению
     */
    private void resetSessionIfOverlaps(Long userId, List<Word> setWords) {
        if (setWords.isEmpty()) {
            return;
        }
        Optional<StudySession> sessionOpt = studySessionService.getStudySessionByUserId(userId);
        if (sessionOpt.isEmpty() || sessionOpt.get().getStudyWords() == null) {
            return;
        }
        Set<Long> setWordIds = setWords.stream()
                .map(Word::getId)
                .collect(Collectors.toSet());

        boolean overlaps = sessionOpt.get().getStudyWords().stream()
                .map(StudyWord::getWordId)
                .anyMatch(setWordIds::contains);

        if (overlaps) {
            studySessionService.remove(userId);
            log.info("Учебная сессия сброшена при удалении набора у пользователя id: {}", userId);
        }
    }

    /**
     * Парсит список строковых кодов сложности в список enum {@link Difficulty}.
     * Невалидные и пустые значения молча отбрасываются. Результат дедуплицирован.
     *
     * @param rawDifficulties список строковых кодов ({@code null} или пустой — вернётся пустой список)
     * @return список уникальных распарсенных значений (пустой при отсутствии валидных)
     */
    private List<Difficulty> parseDifficulties(List<String> rawDifficulties) {
        if (rawDifficulties == null || rawDifficulties.isEmpty()) {
            return List.of();
        }
        return rawDifficulties.stream()
                .map(this::parseDifficulty)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * Парсит список строковых категорий в список констант {@link Category}.
     * Регистронезависимо. {@code null}, пустые/blank строки и неизвестные значения
     * молча отбрасываются (консистентно с {@link #parseDifficulties}). Результат дедуплицирован.
     *
     * @param rawCategories список строк ({@code null} или пустой — вернётся пустой список)
     * @return список уникальных распарсенных категорий
     */
    private List<Category> parseCategories(List<String> rawCategories) {
        if (rawCategories == null || rawCategories.isEmpty()) {
            return List.of();
        }
        return rawCategories.stream()
                .filter(rawValue -> rawValue != null && !rawValue.isBlank())
                .map(this::tryParseCategory)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();
    }

    /**
     * Безопасный парсинг одиночной строки в {@link Category}.
     * Возвращает {@code null} при неизвестном значении (фильтр на каталоге мягкий).
     *
     * @param rawValue строка из query-параметра
     * @return категория или {@code null}
     */
    private Category tryParseCategory(String rawValue) {
        try {
            return Category.fromString(rawValue);
        } catch (UnsupportedCategoryException ex) {
            return null;
        }
    }

    /**
     * Парсит одиночный строковый код сложности в enum.
     * Возвращает {@code null} при null/blank/невалидном значении.
     *
     * @param value строковое значение
     * @return enum или null
     */
    private Difficulty parseDifficulty(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Difficulty.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
