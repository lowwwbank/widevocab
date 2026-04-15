package com.betgroup.backend.service;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.repository.WordExampleRepository;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

/**
 * Сервис для работы со словарём пользователя.
 * Обеспечивает просмотр, удаление слов, управление примерами, переводами и аудио.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DictionaryService {
    private final WordRepository wordRepository;
    private final WordExampleRepository wordExampleRepository;
    private final WordAudioService wordAudioService;
    private final MessageSource messageSource;
    private final AudioService audioService;
    private final YandexApiService yandexApiService;
    private final StudySessionService studySessionService;
    private final UserDictionaryStatsService userDictionaryStatsService;

    /**
     * Возвращает список слов из словаря пользователя с пагинацией и сортировкой.
     *
     * @param offset      смещение от начала списка
     * @param limit       максимальное количество слов
     * @param sortBy      поле сортировки
     * @param userDetails данные аутентифицированного пользователя
     * @return список словарных записей с общим количеством
     */
    public ResponseEntity<DictionaryListResponse> getDictionary(int offset, int limit, String sortBy, CustomUserDetails userDetails) {
        WordStatus status = switch (sortBy) {
            case "learned" -> WordStatus.LEARNED;
            case "repeat" -> WordStatus.LEARNING;
            case "new" -> WordStatus.NEW;
            default -> null;
        };

        List<Word> words = wordRepository.findByUserIdWithOffset(
                userDetails.getUserId(),
                userDetails.getStudyLanguage(),
                userDetails.getNativeLanguage(),
                offset,
                limit,
                sortBy,
                status != null ? status.name() : null
        );

        log.debug("Получено {} слов из словаря пользователя id: {}", words.size(), userDetails.getUserId());

        // Маппинг и возврат результата
        List<DictionaryListResponse.DictionaryEntry> entries = words.stream()
                .map(word -> {
                    DictionaryListResponse.DictionaryEntry dto = new DictionaryListResponse.DictionaryEntry();
                    dto.setId(word.getId());
                    dto.setLangFrom(word.getUserLangWord());
                    dto.setLangTo(word.getStudyLangWord());
                    dto.setStatus(word.getStatus().name().toLowerCase());
                    dto.setAudioId(word.getWordAudio() != null ? word.getWordAudio().getId() : null);
                    dto.setExamples(
                            word.getExamples().stream()
                                    .map(WordExample::getSentence)
                                    .collect(Collectors.toList())
                    );
                    return dto;
                })
                .toList();

        long total = status != null
                ? wordRepository.countByUserIdAndStudyLanguageAndNativeLanguageAndStatus(
                        userDetails.getUserId(), userDetails.getStudyLanguage(), userDetails.getNativeLanguage(), status)
                : wordRepository.countByUserIdAndStudyLanguageAndNativeLanguage(
                        userDetails.getUserId(), userDetails.getStudyLanguage(), userDetails.getNativeLanguage());

        DictionaryListResponse response = new DictionaryListResponse();
        response.setDictionary(entries);
        response.setTotal(total);

        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает метаданные аудиозаписи произношения слова из словаря пользователя.
     * Использует кешированное аудио из БД; если у слова нет аудио (было добавлено из набора),
     * синтезирует через Yandex TTS один раз и сохраняет — последующие вызовы возвращают
     * существующее аудио без обращений к Yandex.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово для получения аудио
     * @return метаданные аудиозаписи
     */
    public ResponseEntity<?> getAudio(CustomUserDetails userDetails, String word) {
        log.debug("Запрос аудио для слова '{}', пользователь id: {}", word, userDetails.getUserId());
        Word dbWord = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(
                        userDetails.getUserId(), word, userDetails.getStudyLanguage(), userDetails.getNativeLanguage())
                .orElseThrow(WordNotFoundException::new);
        WordAudio audio = wordAudioService.ensureAudio(dbWord);
        if (audio == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(new WordAudioDto(
                audio.getId(),
                audio.getAudioData(),
                audio.getFormat(),
                audio.getDuration()
        ));
    }

    /**
     * Возвращает примеры использования слова из словаря пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово для получения примеров
     * @return список примеров использования
     */
    @Transactional
    public ResponseEntity<WordExamplesDto> getWordExamples(CustomUserDetails userDetails, String word) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(
                userDetails.getUserId(), word, userDetails.getStudyLanguage(), userDetails.getNativeLanguage())
                .orElseThrow(WordNotFoundException::new);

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

        log.debug("Получено {} примеров для слова '{}' пользователя id: {}", examplesDto.size(), word, userDetails.getUserId());
        return ResponseEntity.ok(wordExamplesDto);
    }

    /**
     * Удаляет слово из словаря пользователя и сбрасывает учебную сессию при необходимости.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово для удаления
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Transactional
    public ResponseEntity<SuccessApiResponse> deleteWord(CustomUserDetails userDetails, String word, Locale locale) {
        Optional<Word> wordOptional = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(
                userDetails.getUserId(), word, userDetails.getStudyLanguage(), userDetails.getNativeLanguage());

        if (wordOptional.isEmpty()) {
            log.warn("Слово '{}' не найдено в словаре пользователя id: {}", word, userDetails.getUserId());
            return ResponseEntity.badRequest().body(new SuccessApiResponse(false, messageSource.getMessage("error.word.not.found", null, locale)));
        }

        Word entity = wordOptional.get();
        WordStatus status = entity.getStatus();

        wordRepository.delete(entity);

        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());
        if (sessionOptional.isPresent()
                && sessionOptional.get().getStudyWords() != null
                && sessionOptional.get().getStudyWords().stream().anyMatch(studyWord -> studyWord.getWord().equalsIgnoreCase(word))) {
            studySessionService.remove(userDetails.getUserId());
            log.info("Учебная сессия сброшена при удалении слова '{}' для пользователя id: {}", word, userDetails.getUserId());
        }

        userDictionaryStatsService.removeWord(userDetails.getUserId(), status);

        log.info("Слово '{}' удалено из словаря пользователя id: {}", word, userDetails.getUserId());
        return ResponseEntity.ok(new SuccessApiResponse(true, messageSource.getMessage("word.delete.success", null, locale)));
    }

    /**
     * Добавляет пример использования слова в словарь пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово, к которому добавляется пример
     * @param exampleDto  объект с текстом примера
     * @return добавленный пример
     */
    @Transactional
    public ResponseEntity<WordExamplesDto.Example> addWordExample(CustomUserDetails userDetails, String word, WordExamplesDto.Example exampleDto) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(
                userDetails.getUserId(), word, userDetails.getStudyLanguage(), userDetails.getNativeLanguage())
                .orElseThrow(WordNotFoundException::new);

        WordExample wordExample = new WordExample();
        wordExample.setSentence(exampleDto.getText());
        wordExample.setWord(wordEntity);

        wordEntity.getExamples().add(wordExample);

        wordExampleRepository.save(wordExample);
        wordExampleRepository.flush();

        exampleDto.setId(String.valueOf(wordExample.getId()));

        log.info("Добавлен пример для слова '{}' пользователя id: {}", word, userDetails.getUserId());
        return ResponseEntity.ok(exampleDto);
    }

    /**
     * Изменяет перевод слова в словаре пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово для изменения перевода
     * @param request     запрос с новым переводом
     * @return обновлённый перевод
     */
    public ResponseEntity<ChangeTranslationResponse> changeTranslation(CustomUserDetails userDetails, String word, AddTranslationRequest request) {
        Word wordEntity = wordRepository.findByUserIdAndStudyLangWordIgnoreCaseAndStudyLanguageAndNativeLanguage(
                userDetails.getUserId(), word, userDetails.getStudyLanguage(), userDetails.getNativeLanguage())
                .orElseThrow(WordNotFoundException::new);

        wordEntity.setUserLangWord(request.getTranslation());
        wordRepository.save(wordEntity);

        ChangeTranslationResponse response = new ChangeTranslationResponse();
        response.setSuccess(Boolean.TRUE);
        response.setWord(new ChangeTranslationResponse.Word(word, request.getTranslation()));

        log.info("Перевод слова '{}' изменён для пользователя id: {}", word, userDetails.getUserId());
        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает аудиофайл произношения по идентификатору записи.
     *
     * @param audioId идентификатор аудиозаписи
     * @return бинарные данные аудиофайла
     */
    public ResponseEntity<?> getAudioFileById(Long audioId) {
        log.debug("Запрос аудиофайла по id: {}", audioId);
        WordAudio wordAudio = audioService.findById(audioId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentLength(wordAudio.getAudioData().length);

        return new ResponseEntity<>(wordAudio.getAudioData(), headers, HttpStatus.OK);
    }
}
