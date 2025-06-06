package com.betgroup.backend.repository;

import com.betgroup.backend.entities.redis.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StudySessionRepository  extends JpaRepository<StudySession, Long> {
    Optional<StudySession> findByUserId(Long userId);
}
