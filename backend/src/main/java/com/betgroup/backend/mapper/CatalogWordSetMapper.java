package com.betgroup.backend.mapper;

import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogCreateWordSetRequest.WordItemRequest;
import com.betgroup.backend.dtos.wordset.CatalogUpdateWordSetRequest;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetDetailsResponse.WordItemResponse;
import com.betgroup.backend.dtos.wordset.CatalogWordSetListResponse.CatalogWordSetSummary;
import com.betgroup.backend.dtos.wordset.CatalogWordSetResponse;
import com.betgroup.backend.entities.WordSet;
import com.betgroup.backend.entities.WordSetItem;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import java.util.List;

/**
 * Маппер для админских операций над наборами слов.
 * Преобразует запросы в сущности и сущности в ответы каталога.
 */
@Mapper
public interface CatalogWordSetMapper {

    /**
     * Собирает сущность нового набора из админского запроса.
     * Проставляет {@code ownerId=null}, {@code createdAt=now}, {@code wordCount=words.size()}.
     * Поле {@code items} заполняется сервисом отдельно (нужен синтез аудио).
     *
     * @param request запрос на создание
     * @return сущность WordSet без связанных items
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "createdAt", expression = "java(java.time.Instant.now())")
    @Mapping(target = "wordCount", source = "words", qualifiedByName = "countWords")
    @Mapping(target = "items", ignore = true)
    WordSet toEntity(CatalogCreateWordSetRequest request);

    /**
     * Вспомогательный метод MapStruct: считает количество слов в запросе.
     *
     * @param words список слов из запроса
     * @return размер списка или 0, если список отсутствует
     */
    @Named("countWords")
    default int countWords(List<CatalogCreateWordSetRequest.WordItemRequest> words) {
        return words == null ? 0 : words.size();
    }

    /**
     * Собирает WordSetItem из запроса слова без аудио и без связки с родителем.
     * Аудио и {@code wordSet} сервис проставляет после вызова.
     *
     * @param request запрос на слово в наборе
     * @return WordSetItem без audio и wordSet
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "wordSet", ignore = true)
    @Mapping(target = "audio", ignore = true)
    WordSetItem toItem(WordItemRequest request);

    /**
     * Частичное обновление полей набора из запроса.
     * Поля со значением {@code null} в запросе не перезаписывают сущность.
     * Поле {@code words} обрабатывается сервисом отдельно (полная замена items).
     *
     * @param request данные обновления
     * @param target  обновляемая сущность
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "wordCount", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "studyLanguage", ignore = true)
    @Mapping(target = "nativeLanguage", ignore = true)
    void updateEntity(CatalogUpdateWordSetRequest request, @MappingTarget WordSet target);

    /**
     * Преобразует сущность в краткий ответ для операций создания/обновления.
     *
     * @param wordSet сущность набора
     * @return DTO с базовыми полями
     */
    CatalogWordSetResponse toResponse(WordSet wordSet);

    /**
     * Преобразует сущность в summary для админского списка с внешним значением usersCount.
     * Сложность приходит строкой — используется имя enum.
     *
     * @param wordSet    сущность набора
     * @param usersCount количество пользователей, добавивших набор
     * @return summary для списка
     */
    @Mapping(target = "difficulty", expression = "java(wordSet.getDifficulty().name())")
    @Mapping(target = "usersCount", source = "usersCount")
    CatalogWordSetSummary toSummary(WordSet wordSet, long usersCount);

    /**
     * Преобразует сущность и список слов в детальный админский ответ.
     *
     * @param wordSet    сущность набора
     * @param usersCount количество пользователей, добавивших набор
     * @param words      слова набора в порядке отображения
     * @return детальный ответ для формы редактирования/карточки
     */
    @Mapping(target = "difficulty", expression = "java(wordSet.getDifficulty().name())")
    @Mapping(target = "usersCount", source = "usersCount")
    @Mapping(target = "words", source = "words")
    CatalogWordSetDetailsResponse toDetails(WordSet wordSet, long usersCount, List<WordItemResponse> words);

    /**
     * Преобразует слово набора в DTO с позицией.
     *
     * @param item     слово набора
     * @param position 0-based позиция в списке набора
     * @return DTO слова
     */
    @Mapping(target = "position", source = "position")
    WordItemResponse toItemResponse(WordSetItem item, int position);
}
