package com.betgroup.backend.mapper;

import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.WordSetDetailsResponse.WordSetItemDto;
import com.betgroup.backend.dtos.wordset.WordSetListResponse.WordSetSummary;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * Маппер для пользовательских операций с наборами слов.
 * Преобразует сущности в ответы каталога и детали, а также строит {@link Word}
 * для копирования слова из набора в словарь пользователя.
 */
@Mapper
public interface WordSetMapper {

    /**
     * Преобразует сущность в краткий ответ для каталога.
     * Поле {@code isAdded} передаётся извне (вычисляется по наличию записи в {@code user_word_set}).
     *
     * @param wordSet сущность набора
     * @param isAdded добавлен ли набор в словарь текущего пользователя
     * @return summary
     */
    @Mapping(target = "difficulty", expression = "java(wordSet.getDifficulty().name())")
    @Mapping(target = "added", source = "isAdded")
    WordSetSummary toSummary(WordSet wordSet, boolean isAdded);

    /**
     * Преобразует сущность и список слов в детальный ответ.
     *
     * @param wordSet сущность набора
     * @param words   список слов с признаком isInDictionary
     * @param isAdded добавлен ли набор пользователем
     * @return детали набора
     */
    @Mapping(target = "difficulty", expression = "java(wordSet.getDifficulty().name())")
    @Mapping(target = "added", source = "isAdded")
    @Mapping(target = "words", source = "words")
    WordSetDetailsResponse toDetails(WordSet wordSet, List<WordSetItemDto> words, boolean isAdded);

    /**
     * Преобразует слово набора в DTO слова с признаком наличия в словаре пользователя.
     *
     * @param item           слово набора
     * @param isInDictionary есть ли в словаре
     * @return DTO слова
     */
    @Mapping(target = "inDictionary", source = "isInDictionary")
    WordSetItemDto toItemDto(WordSetItem item, boolean isInDictionary);

    /**
     * Собирает слово словаря пользователя из слова набора.
     * Проставляет контекст (userId, языки, wordSetId), статус {@code NEW},
     * текущее время создания и переиспользует {@code audio} из набора (ManyToOne, shared).
     *
     * @param item           слово набора
     * @param userId         идентификатор пользователя
     * @param studyLanguage  код изучаемого языка
     * @param nativeLanguage код нативного языка
     * @param wordSetId      идентификатор набора (для защиты при удалении)
     * @return сущность {@link Word} готовая к сохранению
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "studyLangWord", source = "item.studyLangWord")
    @Mapping(target = "userLangWord", source = "item.userLangWord")
    @Mapping(target = "studyLanguage", source = "studyLanguage")
    @Mapping(target = "nativeLanguage", source = "nativeLanguage")
    @Mapping(target = "wordSetId", source = "wordSetId")
    @Mapping(target = "wordAudio", source = "item.audio")
    @Mapping(target = "status", expression = "java(com.betgroup.backend.entities.WordStatus.NEW)")
    @Mapping(target = "repeatCount", constant = "0")
    @Mapping(target = "createdAt", expression = "java(java.time.Instant.now())")
    @Mapping(target = "lastTraining", ignore = true)
    @Mapping(target = "examples", ignore = true)
    Word toDictionaryWord(WordSetItem item, Long userId, String studyLanguage,
                          String nativeLanguage, Long wordSetId);
}
