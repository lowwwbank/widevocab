package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexDictionaryResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Feign-клиент Yandex Dictionary API.
 * Базовый URL берётся из {@code yandex.dictionary.url}, ключ передаётся явно в каждом вызове.
 */
@FeignClient(name = "yandexDictionary", url = "${yandex.dictionary.url}")
public interface YandexDictionaryClient {

    /**
     * Поиск слова в словаре Яндекса.
     *
     * @param key   API-ключ Yandex Dictionary
     * @param lang  языковая пара в формате "from-to" (например, "en-ru")
     * @param text  слово для поиска
     * @param flags битовая маска флагов (4 = MORPHO — поиск по словоформам)
     * @return структурированный ответ со словарными статьями и вариантами перевода
     */
    @GetMapping("/lookup")
    YandexDictionaryResponse lookup(
            @RequestParam("key") String key,
            @RequestParam("lang") String lang,
            @RequestParam("text") String text,
            @RequestParam(value = "flags", required = false) Integer flags
    );
}
