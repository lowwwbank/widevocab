package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Word;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WordRepository extends JpaRepository<Word, Long> {
    Optional<Word> findByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);
}
