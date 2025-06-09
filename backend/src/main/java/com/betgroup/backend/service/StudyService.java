package com.betgroup.backend.service;

import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.dtos.study.check_request.*;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.NoWordsSelectedException;
import com.betgroup.backend.exception_handling.StudySessionNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.Instant;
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

            if (exerciseStage == ExerciseStage.RESULT){
                session.setCurrentStage(ExerciseStage.MAIN);
                studySessionService.save(session);
            }else if (exerciseStage == ExerciseStage.MAIN){
                studySessionService.remove(userDetails.getUserId());

                for (StudyWord studyWord : session.getStudyWords()) {
                    changeWordStatus(userDetails.getUserId(), studyWord);
                }
            }

            return switch (exerciseStage){
                case ADD_WORD -> ResponseEntity.ok(screenService.getAddWord(userDetails));
                case REMEMBER_WORD -> ResponseEntity.ok(screenService.getRememberWord(session));
                case CHOOSE_ANSWER -> ResponseEntity.ok(screenService.getChooseAnswer(session));
                case SPELLING_INPUT -> ResponseEntity.ok(screenService.getSpellingInput(session));
                case LISTEN_WORD -> ResponseEntity.ok(screenService.getListenWord(session));
                case MAKE_PAIRS -> ResponseEntity.ok(screenService.getMakePairs(session));
                case RESULT -> ResponseEntity.ok(new ResultResponse(
                        messageSource.getMessage("exercises.result.motivational.phrase", null, locale)));
                case MAIN -> ResponseEntity.ok(new MainScreenResponse());
            };
        }else{
            StudySession session = new StudySession();
            session.setUserId(userDetails.getUserId());
            session.setCurrentStage(ExerciseStage.ADD_WORD);
            session.setRepeat(false);

            studySessionService.save(session);

            return ResponseEntity.ok(screenService.getAddWord(userDetails));
        }
    }

    private void changeWordStatus(Long userId, StudyWord word) {
        Word entity = wordsService.getWord(userId, word.getWord()).orElseThrow(WordNotFoundException::new);

        entity.setRepeatCount(entity.getRepeatCount() + 1);
        entity.setStatus(WordStatus.LEARNED);
        entity.setLastTraining(Instant.now());

        wordsService.save(entity);
    }

    public ResponseEntity<?> addWordsToStudy(CustomUserDetails userDetails, SelectedWordsRequest selectedWords) {
        if (selectedWords.getSelectedWords().isEmpty()){
            throw new NoWordsSelectedException();
        }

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

        return ResponseEntity.ok(new SuccessApiResponse(true));
    }

    private ExerciseStage getNewExerciseStage(ExerciseStage oldStage, boolean isRepeat) {
        ExerciseStage[] studyStages = ExerciseStage.values();
        ExerciseStage[] repeatStages = new ExerciseStage[]{
                ExerciseStage.ADD_WORD, ExerciseStage.CHOOSE_ANSWER, ExerciseStage.SPELLING_INPUT, ExerciseStage.RESULT, ExerciseStage.MAIN
        };

        ExerciseStage[] targetStages = isRepeat ? repeatStages : studyStages;

        for (int i = 0; i < targetStages.length - 1; i++) {
            if (targetStages[i] == oldStage) {
                return targetStages[i + 1];
            }
        }

        return ExerciseStage.MAIN;
    }

    private void processWordExercise(StudySession session, String word, boolean check){
        if (check){
            session.getCurrentCompletedWords().add(word);

            if (session.getCurrentCompletedWords().size() == session.getStudyWords().size()){
                session.getCurrentCompletedWords().clear();
                session.setCurrentStage(getNewExerciseStage(session.getCurrentStage(), session.isRepeat()));
                studySessionService.save(session);
            }
        }
    }

    public ResponseEntity<?> checkChooseAnswer(CustomUserDetails userDetails, ChooseAnswerCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.getWord(userDetails.getUserId(), request.getWord()).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getUserLangWord().equalsIgnoreCase(request.getSelectedOptions());
        String rightOption = wordEntity.getUserLangWord();

        processWordExercise(session, rightOption, check);

        ChooseAnswerCheckResponse response = new ChooseAnswerCheckResponse(check, rightOption);
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> checkSpellingInput(CustomUserDetails userDetails, SpellingInputCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByUserLangWord(userDetails.getUserId(), request.getWord()).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getStudyLangWord().toLowerCase().startsWith((request.getCurrentInput() + request.getNextLetter()).toLowerCase());
        String word = wordEntity.getStudyLangWord();

        if ((request.getCurrentInput() + request.getNextLetter()).length() == word.length()){
            processWordExercise(session, word, check);
        }

        return ResponseEntity.ok(new StatusResponse(true));
    }


    public ResponseEntity<?> checkListenWord(CustomUserDetails userDetails, ListenWordCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Optional<Word> wordOptional = wordsService.getWord(userDetails.getUserId(), request.getText());

        if (wordOptional.isPresent()){
            Word word = wordOptional.get();
            boolean check = word.getWordAudio().getId() == Long.parseLong(request.getAudioId());

            processWordExercise(session, word.getStudyLangWord(), check);
            return ResponseEntity.ok(new StatusResponse(true));
        }

        return ResponseEntity.ok(new StatusResponse(false));
    }


    public ResponseEntity<?> checkMakePairs(CustomUserDetails userDetails, MakePairsCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.getWord(userDetails.getUserId(), request.getWord()).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getUserLangWord().equalsIgnoreCase(request.getTranslation());

        processWordExercise(session, wordEntity.getStudyLangWord(), check);
        return ResponseEntity.ok(new StatusResponse(check));
    }

    public ResponseEntity<?> getNextList(CustomUserDetails userDetails) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        session.setSkippedWordBatches(session.getSkippedWordBatches() + 1);
        studySessionService.save(session);

        List<WordDto> wordDtos = screenService.getListWordDtos(userDetails, "new", session.getSkippedWordBatches());

        return ResponseEntity.ok(wordDtos);
    }

    public ResponseEntity<?> getNextScreenRepeat(CustomUserDetails userDetails) {
        List<WordDto> wordDtos = screenService.getListWordDtos(userDetails, "repeat", 0);
        return ResponseEntity.ok(wordDtos);
    }
}
