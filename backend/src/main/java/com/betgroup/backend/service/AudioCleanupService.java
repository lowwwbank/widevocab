package com.betgroup.backend.service;

import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.repository.WordSetItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Сервис очистки осиротевших аудиозаписей.
 * Удаляет {@code WordAudio} из БД, когда на неё не ссылается ни одно слово
 * пользователя (dictionary_words) и ни один элемент набора (word_set_item).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AudioCleanupService {

    private final AudioRepository audioRepository;
    private final WordRepository wordRepository;
    private final WordSetItemRepository wordSetItemRepository;

    /**
     * Удаляет аудиозапись, если на неё больше нет ссылок.
     * Безопасен при {@code audioId == null} — в этом случае ничего не делает.
     *
     * @param audioId идентификатор аудиозаписи (может быть null)
     */
    @Transactional
    public void deleteIfOrphaned(Long audioId) {
        if (audioId == null) {
            return;
        }
        if (wordRepository.existsByWordAudioId(audioId)) {
            return;
        }
        if (wordSetItemRepository.existsByAudioId(audioId)) {
            return;
        }
        audioRepository.deleteById(audioId);
        log.info("Удалена осиротевшая аудиозапись id: {}", audioId);
    }
}
