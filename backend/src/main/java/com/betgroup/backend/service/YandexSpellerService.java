package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexSpellerCorrection;
import feign.FeignException;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Сервис проверки орфографии через бесплатный Yandex Speller API.
 * Используется для подсказки "вы имели в виду X?" в поиске слов.
 * Поддерживает только {@code ru} и {@code en} — для остальных языков возвращает {@link Optional#empty()}.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class YandexSpellerService {

    private static final Set<String> SUPPORTED_LANGUAGES = Set.of("ru", "en");

    private final YandexSpellerClient spellerClient;
    private final MeterRegistry meterRegistry;

    /**
     * Проверяет текст на орфографические ошибки и возвращает исправленный вариант,
     * если хотя бы одна ошибка была исправлена. Подмена выполняется по позициям
     * {@code pos}/{@code len} с первым предложением Speller ({@code s[0]}).
     * Для неподдерживаемых языков клиент не вызывается. Ошибки сети/Feign глотаются.
     *
     * @param text исходный текст для проверки
     * @param lang код языка ({@code ru}/{@code en})
     * @return исправленный текст, либо {@link Optional#empty()} если язык не поддерживается,
     *         ошибок нет, или Speller недоступен
     */
    public Optional<String> getCorrectedText(String text, String lang) {
        if (text == null || lang == null || !SUPPORTED_LANGUAGES.contains(lang)) {
            return Optional.empty();
        }

        return recordYandex(() -> {
            log.debug("Yandex Speller check: '{}' язык {}", text, lang);

            List<YandexSpellerCorrection> corrections;
            try {
                corrections = spellerClient.checkText(text, lang);
            } catch (FeignException e) {
                log.warn("Yandex Speller check '{}' язык {} вернул ошибку: {}", text, lang, e.status());
                throw e;
            }

            if (corrections == null || corrections.isEmpty()) {
                return Optional.empty();
            }

            String corrected = applyCorrections(text, corrections);
            if (corrected.equals(text)) {
                return Optional.empty();
            }
            log.debug("Yandex Speller '{}' -> '{}'", text, corrected);
            return Optional.of(corrected);
        });
    }

    /**
     * Применяет коррекции к исходному тексту. Подмены идут в обратном порядке по позициям,
     * чтобы не сдвигать позиции последующих коррекций.
     *
     * @param text        исходный текст
     * @param corrections список найденных коррекций
     * @return текст с применёнными подменами
     */
    private String applyCorrections(String text, List<YandexSpellerCorrection> corrections) {
        StringBuilder builder = new StringBuilder(text);
        corrections.stream()
                .filter(c -> c != null
                        && c.getPos() != null
                        && c.getLen() != null
                        && c.getS() != null
                        && !c.getS().isEmpty()
                        && c.getPos() >= 0
                        && c.getPos() + c.getLen() <= builder.length())
                .sorted(Comparator.comparingInt(YandexSpellerCorrection::getPos).reversed())
                .forEach(c -> builder.replace(c.getPos(), c.getPos() + c.getLen(), c.getS().getFirst()));
        return builder.toString();
    }

    private Optional<String> recordYandex(Supplier<Optional<String>> call) {
        Timer.Sample sample = Timer.start(meterRegistry);
        String status = "ok";
        try {
            return call.get();
        } catch (FeignException e) {
            status = "error";
            return Optional.empty();
        } catch (RuntimeException e) {
            status = "error";
            throw e;
        } finally {
            sample.stop(meterRegistry.timer("widevocab.yandex.latency", "op", "speller", "status", status));
            meterRegistry.counter("widevocab.yandex.calls", "op", "speller", "status", status).increment();
        }
    }
}
