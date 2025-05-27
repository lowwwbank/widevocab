package com.betgroup.backend.service;

import com.betgroup.backend.entities.WordAudio;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class WordAudioService {
    private final YandexApiService yandexApiService;

    public WordAudio getAudio(String word) {
        byte[] mp3Bytes = yandexApiService.synthesizeWord(word);
        String base64Audio = Base64.getEncoder().encodeToString(mp3Bytes);
        String dataUri = "data:audio/mp3;base64," + base64Audio;

        double duration = calculateMp3DurationInSeconds(mp3Bytes);

        WordAudio wordAudio = new WordAudio();
        wordAudio.setDuration(duration);
        wordAudio.setBase64Audio(dataUri);
        wordAudio.setFormat("mp3");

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
            throw new RuntimeException("Failed to calculate MP3 duration", e);
        }
    }
}
