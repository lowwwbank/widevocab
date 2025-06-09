package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Transactional
public interface WordRepository extends JpaRepository<Word, Long> {
    Optional<Word> findByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);
    Page<Word> findAllByUserId(Long userId, Pageable pageable);
    Page<Word> findAllByUserIdAndStatus(Long userId, WordStatus status, Pageable pageable);
    boolean existsByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);
    void deleteByUserIdAndStudyLangWord(Long userId, String studyLangword);
    Optional<Word> findByUserIdAndUserLangWordIgnoreCase(Long userId, String userLangWord);

    void deleteAllById(Long id);
}
