package com.betgroup.backend.service;

import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.AudioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Сервис для работы с аудиозаписями произношения слов.
 * Обеспечивает поиск аудио по идентификатору.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AudioService {
    private final AudioRepository audioRepository;

    /**
     * Находит аудиозапись по идентификатору.
     *
     * @param id идентификатор аудиозаписи
     * @return найденная аудиозапись
     * @throws WordNotFoundException если аудиозапись не найдена
     */
    public WordAudio findById(long id) {
        log.debug("Поиск аудиозаписи по id: {}", id);
        return audioRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Аудиозапись не найдена по id: {}", id);
                    return new WordNotFoundException("Audio not found for id: " + id);
                });
    }
}
