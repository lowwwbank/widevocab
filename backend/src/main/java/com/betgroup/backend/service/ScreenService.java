package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ScreenService {
    private final AudioService audioService;
    private final DictionaryService dictionaryService;
    @Value("${app.choose.answer.options}")
    private int chooseAnswerOptions;

    private WordDto mapDictionaryEntryToWordDto(DictionaryListResponse.DictionaryEntry entry) {
        WordDto wordDto = new WordDto();
        wordDto.setAudio(Base64.getEncoder().encodeToString(audioService.findById(entry.getAudioId()).getAudioData()));
        wordDto.setWord(entry.getLangTo());
        wordDto.setTranslation(entry.getLangFrom());

        return wordDto;
    }

    public List<WordDto> getListWordDtos(CustomUserDetails userDetails, String sort, int skippedWordBatches){
        ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(skippedWordBatches * 20, 20, sort, userDetails);
        DictionaryListResponse dictionaryListResponse = response.getBody();

        List<DictionaryListResponse.DictionaryEntry> entries = Objects.requireNonNull(dictionaryListResponse).getDictionary();
        return entries.stream().map(this::mapDictionaryEntryToWordDto).toList();
    }

    public AddWordResponse getAddWord(CustomUserDetails userDetails) {
        return new AddWordResponse(getListWordDtos(userDetails, "new", 0), chooseAnswerOptions);
    }

    public RememberWordResponse getRememberWord(StudySession session) {
        return new RememberWordResponse(
                session.getStudyWords()
                        .stream().map(this::mapStudyWordToWordDto).toList());
    }

    public ChooseAnswerResponse getChooseAnswer(StudySession session) {
        List<StudyWord> studyWords = session.getStudyWords();

        List<ChooseAnswerResponse.Word> wordDtos = new ArrayList<>();
        for (StudyWord studyWord : studyWords) {

            List<String> words = new ArrayList<>(studyWords.stream().map(StudyWord::getTranslation).distinct().toList());
            Collections.shuffle(words);

            List<String> options = words.subList(0, Math.min(words.size(), chooseAnswerOptions));
            if (!options.contains(studyWord.getTranslation())) {
                options.removeFirst();
                options.add(studyWord.getTranslation());
            }

            Collections.shuffle(options);

            ChooseAnswerResponse.Word wordDto = new ChooseAnswerResponse.Word();
            wordDto.setWord(studyWord.getWord());
            wordDto.setAudio(Base64.getEncoder().encodeToString(audioService.findById(studyWord.getAudioId()).getAudioData()));
            wordDto.setOptions(options);

            wordDtos.add(wordDto);
        }

        return new ChooseAnswerResponse(wordDtos);
    }

    public SpellingInputResponse getSpellingInput(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        List<SpellingInputResponse.WordLetters> wordDtos = new ArrayList<>();
        for (StudyWord word : words) {
            Map<String, Integer> letters = new HashMap<>();
            for (int i = 0; i < word.getWord().length(); i++) {
                String letter = word.getWord().substring(i, i + 1).toLowerCase();
                letters.putIfAbsent(letter, 0);
                letters.put(letter, letters.get(letter) + 1);
            }

            SpellingInputResponse.WordLetters wordDto = new SpellingInputResponse.WordLetters();
            wordDto.setStudyLangWord(word.getWord());
            wordDto.setUserLangWord(word.getTranslation());
            wordDto.setLetters(letters);

            wordDtos.add(wordDto);
        }

        return new SpellingInputResponse(wordDtos);
    }

    public ListenWordResponse getListenWord(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        List<ListenWordResponse.Exercise> exerciseDtos = new ArrayList<>();
        for (StudyWord word : words) {
            ListenWordResponse.Exercise exerciseDto = new ListenWordResponse.Exercise();
            exerciseDto.setAudio(Base64.getEncoder().encodeToString(audioService.findById(word.getAudioId()).getAudioData()));
            exerciseDto.setAudioId(String.valueOf(word.getAudioId()));
            exerciseDto.setMaxLength(word.getWord().length());

            exerciseDtos.add(exerciseDto);
        }

        return new ListenWordResponse(exerciseDtos);
    }

    public MakePairsResponse getMakePairs(StudySession session) {
        List<StudyWord> words = session.getStudyWords();

        MakePairsResponse.Pairs pairsDto = new MakePairsResponse.Pairs();
        pairsDto.setText(new ArrayList<>());
        pairsDto.setTranslation(new ArrayList<>());

        for (StudyWord word : words) {
            pairsDto.getText().add(word.getWord());
            pairsDto.getTranslation().add(word.getTranslation());
        }

        Collections.shuffle(pairsDto.getTranslation());

        return new MakePairsResponse(pairsDto);
    }


    private WordDto  mapStudyWordToWordDto(StudyWord studyWord) {
        WordDto wordDto = new WordDto();
        wordDto.setAudio(Base64.getEncoder().encodeToString(audioService.findById(studyWord.getAudioId()).getAudioData()));
        wordDto.setWord(studyWord.getWord());
        wordDto.setTranslation(studyWord.getTranslation());

        return wordDto;
    }
}
