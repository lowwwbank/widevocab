package com.betgroup.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Конфигурация для включения поддержки планировщика задач (@Scheduled).
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
