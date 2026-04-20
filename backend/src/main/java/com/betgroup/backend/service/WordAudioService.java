package com.betgroup.backend.service;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.repository.AudioRepository;
import com.betgroup.backend.repository.WordRepository;
import io.micrometer.core.instrument.MeterRegistry;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Сервис получения аудиозаписей произношения слов.
 * Синтезирует аудио через Yandex API и рассчитывает длительность.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WordAudioService {
    private final YandexApiService yandexApiService;
    private final WordRepository wordRepository;
    private final AudioRepository audioRepository;
    private final LocaleService localeService;
    private final MeterRegistry meterRegistry;

    /**
     * Гарантирует наличие аудиозаписи у слова. Если аудио уже прикреплено — возвращает существующее.
     * Если язык слова не поддерживается для серверной озвучки (es, fr, it) — возвращает null.
     * Иначе синтезирует через Yandex SpeechKit, прикрепляет к слову и сохраняет в БД.
     * Метод идемпотентен и безопасен для повторных вызовов.
     *
     * @param word слово из словаря пользователя
     * @return аудиозапись (существующая или только что созданная), или null для языков без серверной озвучки
     */
    @Transactional
    public WordAudio ensureAudio(Word word) {
        if (word.getWordAudio() != null) {
            meterRegistry.counter("widevocab.tts.cache",
                    "result", "hit",
                    "study_lang", word.getStudyLanguage()).increment();
            return word.getWordAudio();
        }
        if (!localeService.hasBackendTts(word.getStudyLanguage())) {
            return null;
        }
        meterRegistry.counter("widevocab.tts.cache",
                "result", "miss",
                "study_lang", word.getStudyLanguage()).increment();
        log.info("Ленивая подгрузка аудио для слова id: {}", word.getId());
        WordAudio audio = getAudio(word.getStudyLangWord(), word.getStudyLanguage());
        audio = audioRepository.save(audio);
        word.setWordAudio(audio);
        wordRepository.save(word);
        return audio;
    }

    /**
     * Получает аудиозапись произношения слова через синтез речи.
     *
     * @param word слово для синтеза
     * @param lang код языка (en, ru, de)
     * @return объект аудиозаписи с данными и длительностью
     */
    public WordAudio getAudio(String word, String lang) {
        log.debug("Синтез аудио для слова: {}, язык: {}", word, lang);
        byte[] mp3Bytes = yandexApiService.synthesizeWord(word, lang);
        double duration = calculateMp3DurationInSeconds(mp3Bytes);

        WordAudio wordAudio = new WordAudio();
        wordAudio.setDuration(duration);
        wordAudio.setAudioData(mp3Bytes);
        wordAudio.setFormat("mp3");

        log.info("Аудио синтезировано для слова '{}', длительность: {}с", word, String.format("%.2f", duration));
        return wordAudio;
    }

    private double calculateMp3DurationInSeconds(byte[] mp3Bytes) {
        try (InputStream bais = new ByteArrayInputStream(mp3Bytes)) {
            Bitstream bitstream = new Bitstream(bais);
            Header header;
            double totalMs = 0.0;

            while ((header = bitstream.readFrame()) != null) {
                totalMs += header.ms_per_frame();
                bitstream.closeFrame();
            }

            return totalMs / 1000.0;
        } catch (Exception e) {
            log.error("Ошибка расчёта длительности MP3", e);
            throw new RuntimeException("Failed to calculate MP3 duration", e);
        }
    }
}
