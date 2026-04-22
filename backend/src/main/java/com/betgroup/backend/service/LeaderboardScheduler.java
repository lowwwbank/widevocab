package com.betgroup.backend.service;

import com.betgroup.backend.repository.UserWeeklyXpRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Еженедельный rollover недельного XP: каждый понедельник 00:00 UTC архивирует
 * прошлую неделю — проставляет league_id и final_rank в user_weekly_xp.
 * Идемпотентно: повторный запуск за ту же неделю не меняет уже заархивированные строки.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LeaderboardScheduler {

    private final UserWeeklyXpRepository userWeeklyXpRepository;
    private final Clock clock;

    /**
     * Запускается каждый понедельник 00:00 UTC. Архивирует неделю, закончившуюся
     * только что (previousWeekStart = сегодня − 7 дней).
     */
    @Scheduled(cron = "0 0 0 * * MON", zone = "UTC")
    @Transactional
    public void weeklyRollover() {
        LocalDate previousWeekStart = LocalDate.now(clock.withZone(ZoneOffset.UTC)).minusDays(7);
        int archived = userWeeklyXpRepository.archiveWeek(previousWeekStart);
        log.info("Rollover лидерборда завершён: неделя {}, архивировано {} строк",
                previousWeekStart, archived);
    }
}
