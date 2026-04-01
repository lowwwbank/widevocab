package com.betgroup.backend.service;

import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.repository.StudySessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Сервис управления учебными сессиями в Redis.
 * Обеспечивает поиск, сохранение и удаление сессий.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StudySessionService {
    private final StudySessionRepository studySessionRepository;

    /**
     * Находит учебную сессию по идентификатору пользователя.
     *
     * @param userId идентификатор пользователя
     * @return учебная сессия или пустой Optional
     */
    public Optional<StudySession> getStudySessionByUserId(Long userId) {
        log.debug("Поиск учебной сессии для пользователя id: {}", userId);
        return studySessionRepository.findByUserId(userId);
    }

    /**
     * Сохраняет учебную сессию.
     *
     * @param studySession сессия для сохранения
     */
    public void save(StudySession studySession) {
        studySessionRepository.save(studySession);
        log.debug("Учебная сессия сохранена для пользователя id: {}", studySession.getUserId());
    }

    /**
     * Удаляет учебную сессию пользователя.
     *
     * @param userId идентификатор пользователя
     */
    public void remove(Long userId) {
        studySessionRepository.deleteById(userId);
        log.info("Учебная сессия удалена для пользователя id: {}", userId);
    }
}
