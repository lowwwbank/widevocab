package com.betgroup.backend.service;

import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.repository.StudySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudySessionService {
    private final StudySessionRepository studySessionRepository;


    public Optional<StudySession> getStudySessionByUserId(Long userId) {
        return studySessionRepository.findByUserId(userId);
    }

    public void save(StudySession studySession) {
        studySessionRepository.save(studySession);
    }

    public void remove(Long userId) {
        studySessionRepository.removeByUserId(userId);
    }
}
