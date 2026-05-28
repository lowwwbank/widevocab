package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.dtos.WordAudioDto;
import com.betgroup.backend.dtos.WordState;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Сервис формирования экранов обучения.
 * Генерирует данные для различных типов упражнений: запоминание, выбор ответа, ввод написания и др.
 */
@Service
@Slf4j
public class ScreenService {
    private final AudioService audioService;
    private final DictionaryService dictionaryService;
    private final int chooseAnswerOptions;

    /**
     * Создаёт сервис формирования экранов обучения.
     *
     * @param audioService        сервис аудио
     * @param dictionaryService   сервис словаря
     * @param chooseAnswerOptions количество слов в учебной подборке
     */
    public ScreenService(
            AudioService audioService,
            DictionaryService dictionaryService,
            @Value("${app.choose.answer.options}") int chooseAnswerOptions
    ) {
        this.audioService = audioService;
        this.dictionaryService = dictionaryService;
        this.chooseAnswerOptions = chooseAnswerOptions;
    }

    /**
     * Формирует {@link WordAudioDto} по идентификатору аудиозаписи.
     *
     * @param audioId идентификатор аудио (может быть null для языков без backend TTS)
     * @return DTO аудио или null
     */
    private WordAudioDto buildWordAudioDto(Long audioId) {
        if (audioId == null) return null;
        var wa = audioService.findById(audioId);
        return new WordAudioDto(wa.getId(), wa.getAudioData(), wa.getFormat(), wa.getDuration());
    }

    /**
     * Определяет, нужно ли строить карту букв для слова. Карта собирается только
     * для study-языков с non-Latin scriptом — сейчас это {@code ru}.
     *
     * @param studyLanguage код изучаемого языка
     * @return {@code true}, если нужно собирать карту букв
     */
    private boolean shouldBuildLetters(String studyLanguage) {
        return "ru".equals(studyLanguage);
    }

    /**
     * Собирает multiset букв слова с приведением к lowercase. Используется в
     * {@link #getSpellingInput} и {@link #getListenWord}.
     *
     * @param word слово для разбора на буквы
     * @return карта буква → количество вхождений
     */
    private Map<String, Integer> buildLettersMap(String word) {
        Map<String, Integer> letters = new HashMap<>();
        for (int i = 0; i < word.length(); i++) {
            String letter = word.substring(i, i + 1).toLowerCase();
            letters.putIfAbsent(letter, 0);
            letters.put(letter, letters.get(letter) + 1);
        }
        return letters;
    }

    private WordDto mapDictionaryEntryToWordDto(DictionaryListResponse.DictionaryEntry entry) {
        WordDto wordDto = new WordDto();
        wordDto.setWordId(entry.getWordId());
        wordDto.setAudio(buildWordAudioDto(entry.getAudioId()));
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
        return getAddWordList(userDetails, sort, skippedWordBatches).getWords();
    }

    /**
     * Возвращает очередную порцию слов и признак наличия следующих слов.
     *
     * @param userDetails       данные пользователя
     * @param sort              тип сортировки
     * @param skippedWordBatches количество пропущенных батчей
     * @return DTO с порцией слов и флагом продолжения списка
     */
    public AddWordListResponse getAddWordList(CustomUserDetails userDetails, String sort, int skippedWordBatches) {
        int offset = skippedWordBatches * chooseAnswerOptions;
        DictionaryListResponse dictionaryListResponse = dictionaryService.getDictionary(offset, chooseAnswerOptions, sort, userDetails);

        List<DictionaryListResponse.DictionaryEntry> entries = dictionaryListResponse.getDictionary();
        List<WordDto> words = entries.stream().map(this::mapDictionaryEntryToWordDto).toList();
        boolean hasMoreWords = !entries.isEmpty() && offset + entries.size() < dictionaryListResponse.getTotal();

        log.debug("Получено {} слов для экрана (сортировка: {}, пользователь id: {})", entries.size(), sort, userDetails.getUserId());
        return new AddWordListResponse(words, hasMoreWords);
    }

    /**
     * Формирует экран добавления слов на изучение.
     *
     * @param userDetails данные пользователя
     * @return ответ с данными экрана добавления слов
     */
    public AddWordResponse getAddWord(CustomUserDetails userDetails) {
        log.debug("Формирование экрана добавления слов для пользователя id: {}", userDetails.getUserId());
        AddWordListResponse response = getAddWordList(userDetails, WordState.NEW.toValue(), 0);
        return new AddWordResponse(response.getWords(), chooseAnswerOptions, response.isHasMoreWords());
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
            wordDto.setWordId(studyWord.getWordId());
            wordDto.setWord(studyWord.getWord());
            wordDto.setAudio(buildWordAudioDto(studyWord.getAudioId()));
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
            SpellingInputResponse.WordLetters wordDto = new SpellingInputResponse.WordLetters();
            wordDto.setWordId(word.getWordId());
            wordDto.setStudyLangWord(word.getWord());
            wordDto.setUserLangWord(word.getTranslation());
            wordDto.setLetters(buildLettersMap(word.getWord()));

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
        boolean lettersRequired = shouldBuildLetters(session.getStudyLanguage());

        List<ListenWordResponse.Exercise> exerciseDtos = new ArrayList<>();
        for (StudyWord word : words) {
            ListenWordResponse.Exercise exerciseDto = new ListenWordResponse.Exercise();
            exerciseDto.setWordId(word.getWordId());
            exerciseDto.setAudio(buildWordAudioDto(word.getAudioId()));
            exerciseDto.setWord(word.getWord());
            exerciseDto.setMaxLength(word.getWord().length());
            if (lettersRequired) {
                exerciseDto.setLetters(buildLettersMap(word.getWord()));
            }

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
        pairsDto.setWords(new ArrayList<>());
        pairsDto.setTranslation(new ArrayList<>());

        for (StudyWord word : words) {
            MakePairsResponse.WordItem item = new MakePairsResponse.WordItem();
            item.setWordId(word.getWordId());
            item.setText(word.getWord());
            item.setAudio(buildWordAudioDto(word.getAudioId()));
            pairsDto.getWords().add(item);
            pairsDto.getTranslation().add(word.getTranslation());
        }

        Collections.shuffle(pairsDto.getTranslation());

        return new MakePairsResponse(pairsDto);
    }


    private WordDto mapStudyWordToWordDto(StudyWord studyWord) {
        WordDto wordDto = new WordDto();
        wordDto.setWordId(studyWord.getWordId());
        wordDto.setAudio(buildWordAudioDto(studyWord.getAudioId()));
        wordDto.setWord(studyWord.getWord());
        wordDto.setTranslation(studyWord.getTranslation());

        return wordDto;
    }
}
