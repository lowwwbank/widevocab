package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexSpellerCorrection;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Feign-клиент Yandex Speller API.
 * Бесплатный публичный сервис проверки орфографии, не требует API-ключа.
 * Базовый URL берётся из {@code yandex.speller.url}.
 */
@FeignClient(name = "yandexSpeller", url = "${yandex.speller.url}")
public interface YandexSpellerClient {

    /**
     * Проверяет орфографию в указанном тексте.
     *
     * @param text текст для проверки
     * @param lang код языка (ru, en, uk; либо их комбинации через запятую)
     * @return список найденных ошибок с предложенными вариантами замены
     */
    @GetMapping("/checkText")
    List<YandexSpellerCorrection> checkText(
            @RequestParam("text") String text,
            @RequestParam("lang") String lang
    );
}
