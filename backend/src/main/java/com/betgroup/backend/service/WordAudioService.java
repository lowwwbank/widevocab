package com.betgroup.backend.service;

import com.betgroup.backend.entities.WordAudio;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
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

    /**
     * Получает аудиозапись произношения слова через синтез речи.
     *
     * @param word слово для синтеза
     * @return объект аудиозаписи с данными и длительностью
     */
    public WordAudio getAudio(String word) {
        log.debug("Синтез аудио для слова: {}", word);
        byte[] mp3Bytes = yandexApiService.synthesizeWord(word);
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
