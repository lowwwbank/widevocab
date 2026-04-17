package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.*;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.UserWordSetRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import com.betgroup.backend.repository.WordSetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Сервис управления каталогом наборов слов (админские операции).
 * Создание, обновление, удаление глобальных наборов.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogWordSetService {
    private final WordSetRepository wordSetRepository;
    private final WordSetItemRepository wordSetItemRepository;
    private final UserWordSetRepository userWordSetRepository;
    private final AudioRepository audioRepository;
    private final WordAudioService wordAudioService;
    private final LocaleService localeService;
    private final AudioCleanupService audioCleanupService;

    /**
     * Возвращает постраничный список всех глобальных наборов для админского управления.
     *
     * @param page номер страницы (с 0)
     * @param size размер страницы
     * @return список наборов с метаданными пагинации
     */
    @Transactional(readOnly = true)
    public CatalogWordSetListResponse getAllSets(int page, int size) {
        Page<WordSet> wordSetsPage = wordSetRepository.findAllGlobal(PageRequest.of(page, size));

        List<CatalogWordSetListResponse.CatalogWordSetSummary> sets = wordSetsPage.getContent().stream()
                .map(ws -> new CatalogWordSetListResponse.CatalogWordSetSummary(
                        ws.getId(),
                        ws.getName(),
                        ws.getStudyLanguage(),
                        ws.getNativeLanguage(),
                        ws.getDifficulty().name(),
                        ws.getCategory(),
                        ws.getWordCount(),
                        ws.getImageUrl(),
                        ws.getOwnerId(),
                        userWordSetRepository.countByWordSetId(ws.getId()),
                        ws.getCreatedAt()
                ))
                .toList();

        return new CatalogWordSetListResponse(sets, PaginationInfo.from(wordSetsPage));
    }

    /**
     * Создаёт новый глобальный набор слов.
     * Для TTS-языков синтезирует аудио для каждого слова при создании.
     *
     * @param request данные набора
     * @return сводная информация о созданном наборе
     * @throws UnsupportedLanguageException при невалидных study/native языках или native == study
     */
    @Transactional
    public CatalogWordSetResponse createSet(CatalogCreateWordSetRequest request) {
        validateLanguagePair(request.getStudyLanguage(), request.getNativeLanguage());

        WordSet wordSet = new WordSet();
        wordSet.setName(request.getName());
        wordSet.setShortDescription(request.getShortDescription());
        wordSet.setFullDescription(request.getFullDescription());
        wordSet.setStudyLanguage(request.getStudyLanguage());
        wordSet.setNativeLanguage(request.getNativeLanguage());
        wordSet.setDifficulty(request.getDifficulty());
        wordSet.setCategory(request.getCategory());
        wordSet.setImageUrl(request.getImageUrl());
        wordSet.setOwnerId(null);
        wordSet.setCreatedAt(Instant.now());
        wordSet.setWordCount(request.getWords().size());

        List<WordSetItem> items = buildItems(request.getWords(), request.getStudyLanguage(), wordSet);
        wordSet.setItems(items);

        WordSet saved = wordSetRepository.save(wordSet);
        log.info("Создан набор id: {}, слов: {}, языковая пара: {}-{}",
                saved.getId(), saved.getWordCount(), saved.getStudyLanguage(), saved.getNativeLanguage());

        return toResponse(saved);
    }

    /**
     * Обновляет метаданные и/или список слов набора.
     * Если {@code words} передан — выполняется полная замена.
     *
     * @param id      идентификатор набора
     * @param request данные обновления
     * @return сводная информация о наборе
     * @throws WordSetNotFoundException если набор не найден
     */
    @Transactional
    public CatalogWordSetResponse updateSet(Long id, CatalogUpdateWordSetRequest request) {
        WordSet wordSet = wordSetRepository.findById(id)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + id));

        if (request.getName() != null) wordSet.setName(request.getName());
        if (request.getShortDescription() != null) wordSet.setShortDescription(request.getShortDescription());
        if (request.getFullDescription() != null) wordSet.setFullDescription(request.getFullDescription());
        if (request.getDifficulty() != null) wordSet.setDifficulty(request.getDifficulty());
        if (request.getCategory() != null) wordSet.setCategory(request.getCategory());
        if (request.getImageUrl() != null) wordSet.setImageUrl(request.getImageUrl());

        if (request.getWords() != null) {
            Set<Long> oldAudioIds = new HashSet<>();
            for (WordSetItem oldItem : wordSet.getItems()) {
                if (oldItem.getAudio() != null) {
                    oldAudioIds.add(oldItem.getAudio().getId());
                }
            }

            wordSet.getItems().clear();
            List<WordSetItem> newItems = buildItems(request.getWords(), wordSet.getStudyLanguage(), wordSet);
            wordSet.getItems().addAll(newItems);
            wordSet.setWordCount(newItems.size());

            WordSet saved = wordSetRepository.save(wordSet);

            for (Long audioId : oldAudioIds) {
                audioCleanupService.deleteIfOrphaned(audioId);
            }

            log.info("Обновлён набор id: {}, новое кол-во слов: {}", saved.getId(), saved.getWordCount());
            return toResponse(saved);
        }

        WordSet saved = wordSetRepository.save(wordSet);
        log.info("Обновлены метаданные набора id: {}", saved.getId());
        return toResponse(saved);
    }

    /**
     * Удаляет набор из каталога. Удаляются также слова набора и записи
     * о добавлении пользователями (каскад FK). Аудио чистится через {@link AudioCleanupService}.
     * Скопированные в словари пользователей слова — не затрагиваются
     * (у них своя запись с дополнительным {@code word_set_id}, при удалении обнуляется).
     *
     * @param id идентификатор набора
     * @return результат удаления с количеством затронутых пользователей
     * @throws WordSetNotFoundException если набор не найден
     */
    @Transactional
    public CatalogWordSetDeleteResponse deleteSet(Long id) {
        WordSet wordSet = wordSetRepository.findById(id)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + id));

        int affectedUsers = (int) userWordSetRepository.countByWordSetId(id);

        Set<Long> audioIds = new HashSet<>();
        for (WordSetItem item : wordSet.getItems()) {
            if (item.getAudio() != null) {
                audioIds.add(item.getAudio().getId());
            }
        }

        wordSetRepository.delete(wordSet);

        for (Long audioId : audioIds) {
            audioCleanupService.deleteIfOrphaned(audioId);
        }

        log.info("Удалён набор id: {}, затронуто пользователей: {}", id, affectedUsers);
        return new CatalogWordSetDeleteResponse(true, affectedUsers);
    }

    private void validateLanguagePair(String studyLanguage, String nativeLanguage) {
        if (!localeService.isStudyLanguageSupported(studyLanguage)) {
            throw new UnsupportedLanguageException();
        }
        if (!localeService.isNativeLanguageSupported(nativeLanguage)) {
            throw new UnsupportedLanguageException();
        }
        if (studyLanguage.equals(nativeLanguage)) {
            throw new UnsupportedLanguageException();
        }
    }

    private List<WordSetItem> buildItems(List<CatalogCreateWordSetRequest.WordItemRequest> source,
                                         String studyLanguage, WordSet parent) {
        List<WordSetItem> items = new ArrayList<>();
        boolean hasBackendTts = localeService.hasBackendTts(studyLanguage);

        for (CatalogCreateWordSetRequest.WordItemRequest src : source) {
            WordSetItem item = new WordSetItem();
            item.setWordSet(parent);
            item.setStudyLangWord(src.getStudyLangWord());
            item.setUserLangWord(src.getUserLangWord());

            if (hasBackendTts) {
                WordAudio audio = wordAudioService.getAudio(src.getStudyLangWord(), studyLanguage);
                audio = audioRepository.save(audio);
                item.setAudio(audio);
            }

            items.add(item);
        }
        return items;
    }

    private CatalogWordSetResponse toResponse(WordSet wordSet) {
        return new CatalogWordSetResponse(
                wordSet.getId(),
                wordSet.getName(),
                wordSet.getStudyLanguage(),
                wordSet.getNativeLanguage(),
                wordSet.getWordCount(),
                wordSet.getCreatedAt()
        );
    }
}
