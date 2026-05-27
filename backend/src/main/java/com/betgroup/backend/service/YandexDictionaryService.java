package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexDictionaryResponse;
import feign.FeignException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Сервис взаимодействия с Yandex Dictionary API.
 * Возвращает варианты перевода слова с группировкой по частям речи.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class YandexDictionaryService {

    private static final int FLAG_MORPHO = 4;

    private final YandexDictionaryClient dictionaryClient;
    private final MeterRegistry meterRegistry;

    @Value("${yandex.dictionary.api.key}")
    private String apiKey;

    /**
     * Возвращает варианты перевода слова — по одному из каждой словарной статьи (часть речи).
     * Использует флаг MORPHO, чтобы найти статью по словоформе. При отсутствующей паре
     * или ошибке клиента возвращает пустой список — это позволяет вызывающей стороне применить fallback.
     *
     * @param word     слово для поиска
     * @param langFrom код исходного языка (например, "en")
     * @param langTo   код целевого языка (например, "ru")
     * @return список переводов, по одному на каждую часть речи
     */
    public List<String> lookupTranslations(String word, String langFrom, String langTo) {
        return recordYandex(() -> {
            String langPair = langFrom + "-" + langTo;
            log.debug("Yandex Dictionary lookup: '{}' пара {}", word, langPair);

            YandexDictionaryResponse response;
            try {
                response = dictionaryClient.lookup(apiKey, langPair, word, FLAG_MORPHO);
            } catch (FeignException e) {
                log.warn("Yandex Dictionary lookup '{}' пара {} вернул ошибку: {}", word, langPair, e.status());
                throw e;
            }

            List<YandexDictionaryResponse.Definition> definitions = Optional.ofNullable(response)
                    .map(YandexDictionaryResponse::getDef)
                    .orElse(Collections.emptyList());

            LinkedHashSet<String> seenPos = new LinkedHashSet<>();
            List<String> result = new ArrayList<>();
            for (YandexDictionaryResponse.Definition def : definitions) {
                if (def == null || def.getTr() == null || def.getTr().isEmpty()) {
                    continue;
                }
                String posKey = def.getPos() != null ? def.getPos() : "";
                if (!seenPos.add(posKey)) {
                    continue;
                }
                YandexDictionaryResponse.Translation firstTr = def.getTr().getFirst();
                if (firstTr != null && firstTr.getText() != null && !firstTr.getText().isBlank()) {
                    result.add(firstTr.getText());
                }
            }

            log.debug("Yandex Dictionary lookup '{}' пара {} вернул {} вариантов", word, langPair, result.size());
            return result;
        });
    }

    private List<String> recordYandex(Supplier<List<String>> call) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String status = "ok";
        try {
            return call.get();
        } catch (FeignException e) {
            status = "error";
            return Collections.emptyList();
        } catch (RuntimeException e) {
            status = "error";
            throw e;
        } finally {
            sample.stop(meterRegistry.timer("widevocab.yandex.latency", "op", "dictionary", "status", status));
            meterRegistry.counter("widevocab.yandex.calls", "op", "dictionary", "status", status).increment();
        }
    }
}
