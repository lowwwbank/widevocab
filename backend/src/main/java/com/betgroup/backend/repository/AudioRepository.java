package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordAudio;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для работы с аудиозаписями произношения слов.
 */
public interface AudioRepository extends JpaRepository<WordAudio, Long> {

}
