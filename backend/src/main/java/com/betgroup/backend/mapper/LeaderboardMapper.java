package com.betgroup.backend.mapper;

import com.betgroup.backend.dtos.leaderboard.LeaderboardResponse;
import com.betgroup.backend.dtos.leaderboard.LeaguesResponse;
import com.betgroup.backend.entities.League;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * Маппер DTO лидерборда. Преобразует League → LeagueSummary / LeagueInfo с локализованным
 * именем через MessageSource, и native-row → LeaderboardEntry с name-fallback.
 */
@Component
@RequiredArgsConstructor
public class LeaderboardMapper {

    private final MessageSource messageSource;

    /**
     * Преобразует сущность лиги в краткое DTO с локализованным именем.
     *
     * @param league сущность лиги
     * @return DTO лиги
     */
    public LeaderboardResponse.LeagueSummary toLeagueSummary(League league) {
        if (league == null) {
            return null;
        }
        return new LeaderboardResponse.LeagueSummary(
                league.getId(),
                localizeName(league),
                league.getColor(),
                league.getIcon()
        );
    }

    /**
     * Преобразует сущность лиги в полное DTO для списка лиг.
     *
     * @param league сущность лиги
     * @return DTO полной информации о лиге
     */
    public LeaguesResponse.LeagueInfo toLeagueInfo(League league) {
        return new LeaguesResponse.LeagueInfo(
                league.getId(),
                localizeName(league),
                league.getMinTotalXp(),
                league.getColor(),
                league.getIcon()
        );
    }

    /**
     * Собирает строку лидерборда из результата native-запроса и ранга.
     *
     * @param rank      ранг в лиге (1-based)
     * @param userId    идентификатор пользователя
     * @param name      имя (может быть null/пустым — применится fallback)
     * @param avatarUrl URL аватара, nullable
     * @param xp        недельный XP
     * @return строка лидерборда
     */
    public LeaderboardResponse.LeaderboardEntry buildEntry(int rank,
                                                           Long userId,
                                                           String name,
                                                           String avatarUrl,
                                                           int xp) {
        return new LeaderboardResponse.LeaderboardEntry(
                rank,
                Objects.requireNonNull(userId),
                resolveName(name, userId),
                avatarUrl,
                xp
        );
    }

    /**
     * Локализует название лиги по i18n-ключу. При отсутствии ключа — возвращает сам ключ
     * (поведение ResourceBundleMessageSource.useCodeAsDefaultMessage).
     */
    private String localizeName(League league) {
        return messageSource.getMessage(league.getNameKey(), null, LocaleContextHolder.getLocale());
    }

    /**
     * Формирует отображаемое имя участника лидерборда. Если имя null/пустое —
     * возвращает fallback {@code "User #<id>"}.
     */
    private String resolveName(String name, Long userId) {
        if (name == null || name.isBlank()) {
            return "User #" + userId;
        }
        return name;
    }
}
