package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.study.AddWordResponse;
import com.betgroup.backend.dtos.study.WordDto;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class StudyService {
    private final StudySessionService studySessionService;
    private final DictionaryService dictionaryService;
    private final AudioService audioService;


    public ResponseEntity<?> getNextScreen(CustomUserDetails userDetails) {
        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());

        if (sessionOptional.isPresent()) {
            StudySession session = sessionOptional.get();
            ExerciseStage exerciseStage = session.getCurrentStage();





            return null;
        }else{
            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 20, "oldest", userDetails);
            DictionaryListResponse dictionaryListResponse = response.getBody();

            List<DictionaryListResponse.DictionaryEntry> entries = Objects.requireNonNull(dictionaryListResponse).getDictionary();
            List<WordDto> words = entries.stream().map(this::mapDictionaryEntryToWordDto).toList();

            AddWordResponse addWordResponse = new AddWordResponse(words, 5);
            return ResponseEntity.ok(addWordResponse);
        }
    }

    private WordDto mapDictionaryEntryToWordDto(DictionaryListResponse.DictionaryEntry entry) {
        WordDto wordDto = new WordDto();
        wordDto.setAudio(audioService.findById(entry.getAudioId()).getBase64Audio());
        wordDto.setWord(entry.getLangTo());
        wordDto.setTranslation(entry.getLangFrom());

        return wordDto;
    }
}
