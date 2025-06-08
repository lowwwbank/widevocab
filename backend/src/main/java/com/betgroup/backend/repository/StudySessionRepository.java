package com.betgroup.backend.repository;

import com.betgroup.backend.entities.redis.StudySession;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface StudySessionRepository  extends CrudRepository<StudySession, Long> {
    Optional<StudySession> findByUserId(Long userId);

    void removeByUserId(Long userId);
}
