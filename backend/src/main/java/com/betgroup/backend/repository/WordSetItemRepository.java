package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordSetItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Репозиторий для работы со словами внутри наборов.
 */
@Repository
public interface WordSetItemRepository extends JpaRepository<WordSetItem, Long> {

    /**
     * Возвращает все слова указанного набора.
     *
     * @param wordSetId идентификатор набора
     * @return список слов
     */
    List<WordSetItem> findByWordSetId(Long wordSetId);

    /**
     * Проверяет наличие хотя бы одного слова с указанным аудио.
     *
     * @param audioId идентификатор аудиозаписи
     * @return {@code true}, если хотя бы один WordSetItem ссылается на это аудио
     */
    boolean existsByAudioId(Long audioId);

    /**
     * Удаляет все слова указанного набора.
     *
     * @param wordSetId идентификатор набора
     */
    @Modifying
    @Transactional
    void deleteByWordSetId(Long wordSetId);
}
