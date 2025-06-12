package com.betgroup.backend.service;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordExample;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordExampleRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictionaryService {
    private final WordRepository wordRepository;
    private final WordExampleRepository wordExampleRepository;
    private final WordAudioService wordAudioService;
    private final MessageSource messageSource;
    private final AudioService audioService;
    private final YandexApiService yandexApiService;
    private final StudySessionService studySessionService;
    private final UserDictionaryStatsService userDictionaryStatsService;


    public ResponseEntity<DictionaryListResponse> getDictionary(int offset, int limit, String sortBy, CustomUserDetails userDetails) {
        WordStatus status = switch (sortBy) {
            case "learned" -> WordStatus.LEARNED;
            case "repeat" -> WordStatus.LEARNING;
            case "new" -> WordStatus.NEW;
            default -> null;
        };

        List<Word> words = wordRepository.findByUserIdWithOffset(
                userDetails.getUserId(),
                offset,
                limit,
                sortBy,
                status != null ? status.name() : null
        );

        long total = status != null
                ? wordRepository.countByUserIdAndStatus(userDetails.getUserId(), status)
                : wordRepository.countByUserId(userDetails.getUserId());

        // Маппинг и возврат результата
        List<DictionaryListResponse.DictionaryEntry> entries = words.stream()
                .map(word -> {
                    DictionaryListResponse.DictionaryEntry dto = new DictionaryListResponse.DictionaryEntry();
                    dto.setLangFrom(word.getUserLangWord());
                    dto.setLangTo(word.getStudyLangWord());
                    dto.setStatus(word.getStatus().name().toLowerCase());
                    dto.setAudioId(word.getWordAudio().getId());
                    dto.setExamples(
                            word.getExamples().stream()
                                    .map(WordExample::getSentence)
                                    .collect(Collectors.toList())
                    );
                    return dto;
                })
                .toList();

        DictionaryListResponse response = new DictionaryListResponse();
        response.setDictionary(entries);
        response.setTotal(total);

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<WordAudio> getAudio(String word) {
        WordAudio wordAudio = wordAudioService.getAudio(word);
        return ResponseEntity.ok(wordAudio);
    }

    @Transactional
    public ResponseEntity<WordExamplesDto> getWordExamples(CustomUserDetails userDetails, String word) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCase(userDetails.getUserId(), word).orElseThrow(WordNotFoundException::new);

        List<WordExample> wordExamples = wordEntity.getExamples();

        WordExamplesDto wordExamplesDto = new WordExamplesDto();
        List<WordExamplesDto.Example> examplesDto = new ArrayList<>();

        for (WordExample wordExample : wordExamples) {
            WordExamplesDto.Example exampleDto = new WordExamplesDto.Example();
            exampleDto.setId(String.valueOf(wordExample.getId()));
            exampleDto.setText(wordExample.getSentence());
            exampleDto.setTranslation(wordExample.getTranslation());

            examplesDto.add(exampleDto);
        }

        wordExamplesDto.setExamples(examplesDto);

        return ResponseEntity.ok(wordExamplesDto);
    }

    public ResponseEntity<SuccessApiResponse> deleteWord(CustomUserDetails userDetails, String word, Locale locale) {
        if (wordRepository.existsByUserIdAndStudyLangWordIgnoreCase(userDetails.getUserId(), word)) {
            Optional<Word> wordOptional = wordRepository.deleteByUserIdAndStudyLangWord(userDetails.getUserId(), word);

            Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());
            if (sessionOptional.isPresent() && sessionOptional.get().getStudyWords().stream().anyMatch(studyWord -> studyWord.getWord().equalsIgnoreCase(word))) {
                studySessionService.remove(userDetails.getUserId());
            }
            wordOptional.ifPresent(value -> userDictionaryStatsService.removeWord(userDetails.getUserId(), value.getStatus()));

            return ResponseEntity.ok(new SuccessApiResponse(true, messageSource.getMessage("word.delete.success", null, locale)));

        }

        return ResponseEntity.badRequest().body(new SuccessApiResponse(false, messageSource.getMessage("error.word.not.found", null, locale)));
    }

    public ResponseEntity<WordExamplesDto.Example> addWordExample(CustomUserDetails userDetails, String word, WordExamplesDto.Example exampleDto) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCase(userDetails.getUserId(), word).orElseThrow(WordNotFoundException::new);
        String translation = yandexApiService.translate(exampleDto.getText(), "en", userDetails.getSelectedLang());

        WordExample wordExample = new WordExample();
        wordExample.setSentence(exampleDto.getText());
        wordExample.setTranslation(translation);
        wordExample.setWord(wordEntity);

        wordEntity.getExamples().add(wordExample);

        wordExampleRepository.save(wordExample);
        wordExampleRepository.flush();

        exampleDto.setId(String.valueOf(wordExample.getId()));
        exampleDto.setTranslation(translation);

        return ResponseEntity.ok(exampleDto);
    }

    public ResponseEntity<ChangeTranslationResponse> changeTranslation(CustomUserDetails userDetails, String word, AddTranslationRequest request) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCase(userDetails.getUserId(), word).orElseThrow(WordNotFoundException::new);

        wordEntity.setUserLangWord(request.getTranslation());
        wordRepository.save(wordEntity);

        ChangeTranslationResponse response = new ChangeTranslationResponse();
        response.setSuccess(Boolean.TRUE);
        response.setWord(new ChangeTranslationResponse.Word(word, request.getTranslation()));

        return ResponseEntity.ok(response);
    }

    public ResponseEntity<?> getAudioFileById(Long audioId) {
        WordAudio wordAudio = audioService.findById(audioId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentLength(wordAudio.getAudioData().length);

        return new ResponseEntity<>(wordAudio.getAudioData(), headers, HttpStatus.OK);
    }
}
