package com.betgroup.backend.service;

import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.StudySessionNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudyService {
    private final StudySessionService studySessionService;
    private final MessageSource messageSource;
    private final ScreenService screenService;
    private final WordsService wordsService;


    public ResponseEntity<?> getNextScreen(CustomUserDetails userDetails, Locale locale) {
        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());

        if (sessionOptional.isPresent()) {
            StudySession session = sessionOptional.get();
            ExerciseStage exerciseStage = session.getCurrentStage();

            return switch (exerciseStage){
                case REMEMBER_WORD -> ResponseEntity.ok(screenService.getRememberWord(session));
                case CHOOSE_ANSWER -> ResponseEntity.ok(screenService.getChooseAnswer(session));
                case SPELLING_INPUT -> ResponseEntity.ok(screenService.getSpellingInput(session));
                case LISTEN_WORD -> ResponseEntity.ok(screenService.getListenWord(session));
                case MAKE_PAIRS -> ResponseEntity.ok(screenService.getMakePairs(session));
                case RESULT -> ResponseEntity.ok(new ResultResponse(
                        messageSource.getMessage("exercises.result.motivational.phrase", null, locale)));
                case MAIN -> ResponseEntity.ok(new MainScreenResponse());
                default -> ResponseEntity.internalServerError().build();
            };
        }else{
            StudySession session = new StudySession();
            session.setUserId(userDetails.getUserId());
            session.setCurrentStage(ExerciseStage.ADD_WORD);
            session.setStudyWords(new ArrayList<>());
            session.setCurrentCompletedWords(new HashSet<>());
            session.setRepeat(false);

            studySessionService.save(session);

            return ResponseEntity.ok(screenService.getAddWord(userDetails));
        }
    }


    public ResponseEntity<?> addWordsToStudy(CustomUserDetails userDetails, SelectedWordsRequest selectedWords) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        session.setCurrentStage(ExerciseStage.CHOOSE_ANSWER);

        List<SelectedWordsRequest.Word> selectedWordDtos = selectedWords.getSelectedWords();
        for (SelectedWordsRequest.Word wordDto : selectedWordDtos) {
            Word savedWord = wordsService.getWord(userDetails.getUserId(), wordDto.getWord()).orElseThrow(WordNotFoundException::new);

            StudyWord studyWord = new StudyWord();
            studyWord.setWord(wordDto.getWord());
            studyWord.setTranslation(wordDto.getTranslation());
            studyWord.setAudioId(savedWord.getId());

            session.getStudyWords().add(studyWord);
        }

        studySessionService.save(session);

        return ResponseEntity.ok(Collections.singletonMap("success", true));
    }
}
