package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Сервис формирования экранов обучения.
 * Генерирует данные для различных типов упражнений: запоминание, выбор ответа, ввод написания и др.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ScreenService {
    private final AudioService audioService;
    private final DictionaryService dictionaryService;
    @Value("${app.choose.answer.options}")
    private int chooseAnswerOptions;

    private WordDto mapDictionaryEntryToWordDto(DictionaryListResponse.DictionaryEntry entry) {
        WordDto wordDto = new WordDto();
        wordDto.setAudio(entry.getAudioId() != null
                ? Base64.getEncoder().encodeToString(audioService.findById(entry.getAudioId()).getAudioData())
                : null);
        wordDto.setWord(entry.getLangTo());
        wordDto.setTranslation(entry.getLangFrom());

        return wordDto;
    }

    /**
     * Возвращает список DTO слов из словаря пользователя с заданной сортировкой и пагинацией.
     *
     * @param userDetails       данные пользователя
     * @param sort              тип сортировки
     * @param skippedWordBatches количество пропущенных батчей
     * @return список DTO слов
     */
    public List<WordDto> getListWordDtos(CustomUserDetails userDetails, String sort, int skippedWordBatches){
        ResponseEntity<DictionaryListResponse> response = dictionaryService.getDictionary(skippedWordBatches * 20, 20, sort, userDetails);
        DictionaryListResponse dictionaryListResponse = response.getBody();

        List<DictionaryListResponse.DictionaryEntry> entries = Objects.requireNonNull(dictionaryListResponse).getDictionary();
        log.debug("Получено {} слов для экрана (сортировка: {}, пользователь id: {})", entries.size(), sort, userDetails.getUserId());
        return entries.stream().map(this::mapDictionaryEntryToWordDto).toList();
    }

    /**
     * Формирует экран добавления слов на изучение.
     *
     * @param userDetails данные пользователя
     * @return ответ с данными экрана добавления слов
     */
    public AddWordResponse getAddWord(CustomUserDetails userDetails) {
        log.debug("Формирование экрана добавления слов для пользователя id: {}", userDetails.getUserId());
        return new AddWordResponse(getListWordDtos(userDetails, "new", 0), chooseAnswerOptions);
    }

    /**
     * Формирует экран упражнения «Вспомнить слово».
     *
     * @param session текущая учебная сессия
     * @return ответ с данными экрана
     */
    public RememberWordResponse getRememberWord(StudySession session) {
        log.debug("Формирование экрана «Вспомнить слово» для пользователя id: {}", session.getUserId());
        return new RememberWordResponse(
                session.getStudyWords()
                        .stream().map(this::mapStudyWordToWordDto).toList());
    }

    /**
     * Формирует экран упражнения «Выбрать ответ» с вариантами для каждого слова.
     *
     * @param session текущая учебная сессия
     * @return ответ с данными экрана
     */
    public ChooseAnswerResponse getChooseAnswer(StudySession session) {
        log.debug("Формирование экрана «Выбрать ответ» для пользователя id: {}", session.getUserId());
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
            wordDto.setAudio(studyWord.getAudioId() != null
                    ? Base64.getEncoder().encodeToString(audioService.findById(studyWord.getAudioId()).getAudioData())
                    : null);
            wordDto.setOptions(options);

            wordDtos.add(wordDto);
        }

        return new ChooseAnswerResponse(wordDtos);
    }

    /**
     * Формирует экран упражнения «Ввод написания» с буквами для каждого слова.
     *
     * @param session текущая учебная сессия
     * @return ответ с данными экрана
     */
    public SpellingInputResponse getSpellingInput(StudySession session) {
        log.debug("Формирование экрана «Ввод написания» для пользователя id: {}", session.getUserId());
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

    /**
     * Формирует экран упражнения «Прослушать слово».
     *
     * @param session текущая учебная сессия
     * @return ответ с данными экрана
     */
    public ListenWordResponse getListenWord(StudySession session) {
        log.debug("Формирование экрана «Прослушать слово» для пользователя id: {}", session.getUserId());
        List<StudyWord> words = session.getStudyWords();

        List<ListenWordResponse.Exercise> exerciseDtos = new ArrayList<>();
        for (StudyWord word : words) {
            ListenWordResponse.Exercise exerciseDto = new ListenWordResponse.Exercise();
            if (word.getAudioId() != null) {
                exerciseDto.setAudio(Base64.getEncoder().encodeToString(audioService.findById(word.getAudioId()).getAudioData()));
                exerciseDto.setAudioId(String.valueOf(word.getAudioId()));
            }
            exerciseDto.setWord(word.getWord());
            exerciseDto.setMaxLength(word.getWord().length());

            exerciseDtos.add(exerciseDto);
        }

        return new ListenWordResponse(exerciseDtos);
    }

    /**
     * Формирует экран упражнения «Составить пары».
     *
     * @param session текущая учебная сессия
     * @return ответ с данными экрана
     */
    public MakePairsResponse getMakePairs(StudySession session) {
        log.debug("Формирование экрана «Составить пары» для пользователя id: {}", session.getUserId());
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
        wordDto.setAudio(studyWord.getAudioId() != null
                ? Base64.getEncoder().encodeToString(audioService.findById(studyWord.getAudioId()).getAudioData())
                : null);
        wordDto.setWord(studyWord.getWord());
        wordDto.setTranslation(studyWord.getTranslation());

        return wordDto;
    }
}
