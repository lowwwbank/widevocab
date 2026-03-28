package com.betgroup.backend.service;

import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.AudioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AudioService {
    private final AudioRepository audioRepository;

    public WordAudio findById(long id) {
        return audioRepository.findById(id)
                .orElseThrow(() -> new WordNotFoundException("Audio not found for id: " + id));
    }
}
