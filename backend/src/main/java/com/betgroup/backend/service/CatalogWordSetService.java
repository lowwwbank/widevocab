package com.betgroup.backend.service;

import com.betgroup.backend.dtos.wordset.*;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import com.betgroup.backend.exception_handling.UnsupportedLanguageException;
import com.betgroup.backend.exception_handling.WordSetNotFoundException;
import com.betgroup.backend.mapper.CatalogWordSetMapper;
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
    private final CatalogWordSetMapper catalogWordSetMapper;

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
                .map(wordSet -> catalogWordSetMapper.toSummary(
                        wordSet, userWordSetRepository.countByWordSetId(wordSet.getId())))
                .toList();

        return new CatalogWordSetListResponse(sets, PaginationInfo.from(wordSetsPage));
    }

    /**
     * Возвращает полные данные набора для админской карточки/формы редактирования.
     * Без фильтрации по языковой паре — админ видит любой набор.
     *
     * @param wordSetId идентификатор набора
     * @return детальный ответ с полным списком слов и {@code usersCount}
     * @throws WordSetNotFoundException если набор не найден
     */
    @Transactional(readOnly = true)
    public CatalogWordSetDetailsResponse getWordSetDetails(Long wordSetId) {
        WordSet wordSet = wordSetRepository.findById(wordSetId)
                .orElseThrow(() -> new WordSetNotFoundException("id=" + wordSetId));

        long usersCount = userWordSetRepository.countByWordSetId(wordSetId);

        List<WordSetItem> items = wordSetItemRepository.findByWordSetId(wordSetId);
        List<CatalogWordSetDetailsResponse.WordItemResponse> words = new ArrayList<>(items.size());
        for (int position = 0; position < items.size(); position++) {
            words.add(catalogWordSetMapper.toItemResponse(items.get(position), position));
        }

        return catalogWordSetMapper.toDetails(wordSet, usersCount, words);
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

        WordSet wordSet = catalogWordSetMapper.toEntity(request);

        List<WordSetItem> items = buildItems(request.getWords(), request.getStudyLanguage(), wordSet);
        wordSet.setItems(items);

        WordSet saved = wordSetRepository.save(wordSet);
        log.info("Создан набор id: {}, слов: {}, языковая пара: {}-{}",
                saved.getId(), saved.getWordCount(), saved.getStudyLanguage(), saved.getNativeLanguage());

        return catalogWordSetMapper.toResponse(saved);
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

        catalogWordSetMapper.updateEntity(request, wordSet);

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
            return catalogWordSetMapper.toResponse(saved);
        }

        WordSet saved = wordSetRepository.save(wordSet);
        log.info("Обновлены метаданные набора id: {}", saved.getId());
        return catalogWordSetMapper.toResponse(saved);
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
            WordSetItem item = catalogWordSetMapper.toItem(src);
            item.setWordSet(parent);

            if (hasBackendTts) {
                WordAudio audio = wordAudioService.getAudio(src.getStudyLangWord(), studyLanguage);
                audio = audioRepository.save(audio);
                item.setAudio(audio);
            }

            items.add(item);
        }
        return items;
    }
}
