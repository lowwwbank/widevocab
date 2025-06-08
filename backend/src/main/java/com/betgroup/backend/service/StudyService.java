package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StudyService {
    private final StudySessionService studySessionService;
    private final DictionaryService dictionaryService;
    private final AudioService audioService;
    private final MessageSource messageSource;

    @Value("${app.choose.answer.options}")
    private int chooseAnswerOptions;


    public ResponseEntity<?> getNextScreen(CustomUserDetails userDetails, Locale locale) {
        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());

        if (sessionOptional.isPresent()) {
            StudySession session = sessionOptional.get();
            ExerciseStage exerciseStage = session.getCurrentStage();

            return switch (exerciseStage){
                case REMEMBER_WORD -> ResponseEntity.ok(getRememberWord(session));
                case CHOOSE_ANSWER -> ResponseEntity.ok(getChooseAnswer(session));
                case SPELLING_INPUT -> ResponseEntity.ok(getSpellingInput(session));
                case LISTEN_WORD -> ResponseEntity.ok(getListenWord(session));
                case MAKE_PAIRS -> ResponseEntity.ok(getMakePairs(session));
                case RESULT -> ResponseEntity.ok(new ResultResponse(
                        messageSource.getMessage("exercises.result.motivational.phrase", null, locale)));
                case MAIN -> ResponseEntity.ok(new MainScreenResponse());
                default -> ResponseEntity.internalServerError().build();
            };
        }else{
            ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(0, 20, "oldest", userDetails);
            DictionaryListResponse dictionaryListResponse = response.getBody();

            List<DictionaryListResponse.DictionaryEntry> entries = Objects.requireNonNull(dictionaryListResponse).getDictionary();
            List<WordDto> words = entries.stream().map(this::mapDictionaryEntryToWordDto).toList();

            AddWordResponse addWordResponse = new AddWordResponse(words, chooseAnswerOptions);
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

    private RememberWordResponse getRememberWord(StudySession session) {
        return new RememberWordResponse(
                session.getStudyWords()
                        .stream().map(this::mapStudyWordToWordDto).toList());
    }

    private ChooseAnswerResponse getChooseAnswer(StudySession session) {
        List<StudyWord> studyWords = session.getStudyWords();

        List<ChooseAnswerResponse.Word> wordDtos = new ArrayList<>();
        for (StudyWord studyWord : studyWords) {

            List<String> words = new ArrayList<>(studyWords.stream().map(StudyWord::getWord).toList());
            Collections.shuffle(words);

            List<String> options = words.subList(0, chooseAnswerOptions);
            if (!options.contains(studyWord.getWord())) {
                options.removeFirst();
                options.add(studyWord.getWord());
            }

            Collections.shuffle(options);

            ChooseAnswerResponse.Word wordDto = new ChooseAnswerResponse.Word();
            wordDto.setWord(studyWord.getWord());
            wordDto.setAudio(audioService.findById(studyWord.getAudioId()).getBase64Audio());
            wordDto.setOptions(options);

            wordDtos.add(wordDto);
        }

        return new ChooseAnswerResponse(wordDtos);
    }

    private SpellingInputResponse getSpellingInput(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        List<SpellingInputResponse.WordLetters> wordDtos = new ArrayList<>();
        for (StudyWord word : words) {
            Map<String, Integer> letters = new HashMap<>();
            for (int i = 0; i < word.getWord().length(); i++) {
                String letter = word.getWord().substring(i, i + 1);
                letters.putIfAbsent(letter, 0);
                letters.put(letter, letters.get(letter) + 1);
            }

            SpellingInputResponse.WordLetters wordDto = new SpellingInputResponse.WordLetters();
            wordDto.setWord(word.getTranslation());
            wordDto.setLetters(letters);

            wordDtos.add(wordDto);
        }

        return new SpellingInputResponse(wordDtos);
    }

    private ListenWordResponse getListenWord(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        List<ListenWordResponse.Exercise> exerciseDtos = new ArrayList<>();
        for (StudyWord word : words) {
            ListenWordResponse.Exercise exerciseDto = new ListenWordResponse.Exercise();
            exerciseDto.setAudio(audioService.findById(word.getAudioId()).getBase64Audio());
            exerciseDto.setAudioId(String.valueOf(word.getAudioId()));
            exerciseDto.setMaxLength(word.getWord().length());

            exerciseDtos.add(exerciseDto);
        }

        return new ListenWordResponse(exerciseDtos);
    }

    private MakePairsResponse getMakePairs(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        MakePairsResponse.Pairs pairsDto = new MakePairsResponse.Pairs();

        for (StudyWord word : words) {
            pairsDto.getText().add(word.getWord());
            pairsDto.getTranslation().add(word.getTranslation());
        }

        return new MakePairsResponse(pairsDto);
    }


    private WordDto  mapStudyWordToWordDto(StudyWord studyWord) {
        WordDto wordDto = new WordDto();
        wordDto.setAudio(audioService.findById(studyWord.getAudioId()).getBase64Audio());
        wordDto.setWord(studyWord.getWord());
        wordDto.setTranslation(studyWord.getTranslation());

        return wordDto;
    }
}
