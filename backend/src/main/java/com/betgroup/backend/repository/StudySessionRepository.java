package com.betgroup.backend.repository;

import com.betgroup.backend.entities.redis.StudySession;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Репозиторий для работы с учебными сессиями в Redis.
 */
@Repository
public interface StudySessionRepository  extends CrudRepository<StudySession, Long> {

    /**
     * Находит учебную сессию по идентификатору пользователя.
     *
     * @param userId идентификатор пользователя
     * @return Optional с учебной сессией или пустой
     */
    Optional<StudySession> findByUserId(Long userId);

}
