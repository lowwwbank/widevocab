package com.betgroup.backend.repository;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
public interface WordRepository extends JpaRepository<Word, Long> {
    @Query(value = """
    SELECT * FROM dictionary_words
    WHERE user_id = :userId
    AND (:status IS NULL OR status = :status)
    ORDER BY
        CASE WHEN :sort = 'newest' THEN created_at END DESC,
        CASE WHEN :sort = 'oldest' THEN created_at END,
        CASE WHEN :sort = 'az' THEN study_lang_word END,
        CASE WHEN :sort = 'za' THEN study_lang_word END DESC,
        created_at DESC
    LIMIT :limit OFFSET :offset
    """, nativeQuery = true)
    List<Word> findByUserIdWithOffset(
            @Param("userId") Long userId,
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("sort") String sort,
            @Param("status") String status
    );
    long countByUserIdAndStatus(Long userId, WordStatus status);
    long countByUserId(Long userId);

    Optional<Word> findByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);
    boolean existsByUserIdAndStudyLangWordIgnoreCase(Long userId, String studyLangword);
    Optional<Word> deleteByUserIdAndStudyLangWord(Long userId, String studyLangword);
    Optional<Word> findByUserIdAndUserLangWordIgnoreCase(Long userId, String userLangWord);

    void deleteAllById(Long id);
}
