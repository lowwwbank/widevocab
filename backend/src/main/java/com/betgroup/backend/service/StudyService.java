package com.betgroup.backend.service;

import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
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
            return ResponseEntity.ok(screenService.getAddWord(userDetails));
        }
    }


}
