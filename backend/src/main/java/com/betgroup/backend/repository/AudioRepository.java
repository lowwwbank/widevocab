package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordAudio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы с аудиозаписями произношения слов.
 */
@Repository
public interface AudioRepository extends JpaRepository<WordAudio, Long> {

}
