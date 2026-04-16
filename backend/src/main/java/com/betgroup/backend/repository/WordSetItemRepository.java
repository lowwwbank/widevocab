package com.betgroup.backend.repository;

import com.betgroup.backend.entities.WordSetItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Репозиторий для работы со словами внутри наборов.
 */
@Repository
public interface WordSetItemRepository extends JpaRepository<WordSetItem, Long> {
}
