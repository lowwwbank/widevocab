package com.betgroup.backend.service;

import com.betgroup.backend.entities.Word;
import com.betgroup.backend.repository.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WordService {
    private final WordRepository wordRepository;

    public Optional<Word> getWord(Long userId, String studyLangWord) {
        return wordRepository.findByUserIdAndStudyLangWordIgnoreCase(userId, studyLangWord);
    }

    public void save(Word word) {
        wordRepository.save(word);
    }
}
