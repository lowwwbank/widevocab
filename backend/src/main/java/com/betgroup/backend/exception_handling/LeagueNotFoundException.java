package com.betgroup.backend.exception_handling;

/**
 * Исключение, выбрасываемое когда лига не найдена по идентификатору
 * (несуществующий или некорректный {@code leagueId} в запросе лидерборда).
 */
public class LeagueNotFoundException extends RuntimeException {
}
