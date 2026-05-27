package com.betgroup.backend.repository;

import com.betgroup.backend.entities.League;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий справочника лиг. Все данные заполняются seed-миграцией V26,
 * runtime-изменения не ожидаются — сервис кеширует список в памяти через @PostConstruct.
 */
@Repository
public interface LeagueRepository extends JpaRepository<League, Long> {

    /**
     * Возвращает все лиги от низшей к высшей.
     *
     * @return список лиг, отсортированный по sortOrder ASC
     */
    List<League> findAllByOrderBySortOrderAsc();
}
