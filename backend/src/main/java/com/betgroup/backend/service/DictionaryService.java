package com.betgroup.backend.service;

import com.betgroup.backend.dtos.*;
import com.betgroup.backend.entities.*;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.exception_handling.WordExampleNotFoundException;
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
    private final AudioCleanupService audioCleanupService;

    /**
     * Возвращает список слов из словаря пользователя с пагинацией и сортировкой.
     *
     * @param offset      смещение от начала списка
     * @param limit       максимальное количество слов
     * @param sortBy      поле сортировки
     * @param userDetails данные аутентифицированного пользователя
     * @return список словарных записей с общим количеством
     */
    public DictionaryListResponse getDictionary(int offset, int limit, String sortBy, CustomUserDetails userDetails) {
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

        List<DictionaryListResponse.DictionaryEntry> entries = words.stream()
                .map(word -> {
                    DictionaryListResponse.DictionaryEntry dto = new DictionaryListResponse.DictionaryEntry();
                    dto.setWordId(word.getId());
                    dto.setLangFrom(word.getUserLangWord());
                    dto.setLangTo(word.getStudyLangWord());
                    dto.setStatus(word.getStatus().name().toLowerCase());
                    dto.setAudioId(word.getWordAudio() != null ? word.getWordAudio().getId() : null);
                    dto.setExamples(
                            word.getExamples().stream()
                                    .map(this::toExampleDto)
                                    .collect(Collectors.toList())
                    );
                    return dto;
                })
                .toList();

        long total = status != null
                ? wordRepository.countByLanguagePairAndStatus(
                        userDetails.getUserId(), userDetails.getStudyLanguage(), userDetails.getNativeLanguage(), status)
                : wordRepository.countByLanguagePair(
                        userDetails.getUserId(), userDetails.getStudyLanguage(), userDetails.getNativeLanguage());

        DictionaryListResponse response = new DictionaryListResponse();
        response.setDictionary(entries);
        response.setTotal(total);

        return response;
    }

    /**
     * Возвращает метаданные аудиозаписи произношения слова из словаря пользователя.
     * Использует кешированное аудио из БД; если у слова нет аудио (было добавлено из набора),
     * синтезирует через Yandex TTS один раз и сохраняет — последующие вызовы возвращают
     * существующее аудио без обращений к Yandex.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор записи слова в словаре
     * @return метаданные аудиозаписи
     */
    public ResponseEntity<WordAudioDto> getAudio(CustomUserDetails userDetails, Long wordId) {
        log.debug("Запрос аудио для слова id: {}, пользователь id: {}", wordId, userDetails.getUserId());
        Word dbWord = findOwnedWord(userDetails, wordId);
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
     * @param wordId      идентификатор записи слова в словаре
     * @return список примеров использования
     */
    @Transactional
    public ResponseEntity<WordExamplesDto> getWordExamples(CustomUserDetails userDetails, Long wordId) {
        Word wordEntity = findOwnedWord(userDetails, wordId);

        List<WordExamplesDto.Example> examplesDto = wordEntity.getExamples().stream()
                .map(this::toExampleDto)
                .collect(Collectors.toList());

        WordExamplesDto wordExamplesDto = new WordExamplesDto();
        wordExamplesDto.setExamples(examplesDto);

        log.debug("Получено {} примеров для слова id: {} пользователя id: {}", examplesDto.size(), wordId, userDetails.getUserId());
        return ResponseEntity.ok(wordExamplesDto);
    }

    /**
     * Удаляет слово из словаря пользователя и сбрасывает учебную сессию при необходимости.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор записи слова в словаре
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Transactional
    public ResponseEntity<SuccessApiResponse> deleteWord(CustomUserDetails userDetails, Long wordId, Locale locale) {
        Optional<Word> wordOptional = wordRepository.findById(wordId)
                .filter(w -> w.getUserId().equals(userDetails.getUserId()));

        if (wordOptional.isEmpty()) {
            log.warn("Слово id: {} не найдено в словаре пользователя id: {}", wordId, userDetails.getUserId());
            return ResponseEntity.badRequest().body(new SuccessApiResponse(false, messageSource.getMessage("error.word.not.found", null, locale)));
        }

        Word entity = wordOptional.get();
        Long audioId = entity.getWordAudio() != null ? entity.getWordAudio().getId() : null;

        wordRepository.delete(entity);
        audioCleanupService.deleteIfOrphaned(audioId);

        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());
        if (sessionOptional.isPresent()
                && sessionOptional.get().getStudyWords() != null
                && sessionOptional.get().getStudyWords().stream().anyMatch(studyWord -> wordId.equals(studyWord.getWordId()))) {
            studySessionService.remove(userDetails.getUserId());
            log.info("Учебная сессия сброшена при удалении слова id: {} для пользователя id: {}", wordId, userDetails.getUserId());
        }

        log.info("Слово id: {} удалено из словаря пользователя id: {}", wordId, userDetails.getUserId());
        return ResponseEntity.ok(new SuccessApiResponse(true, messageSource.getMessage("word.delete.success", null, locale)));
    }

    /**
     * Добавляет пример использования слова в словарь пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор записи слова в словаре
     * @param exampleDto  объект с текстом примера
     * @return добавленный пример
     */
    @Transactional
    public ResponseEntity<WordExamplesDto.Example> addWordExample(CustomUserDetails userDetails, Long wordId, WordExamplesDto.Example exampleDto) {
        Word wordEntity = findOwnedWord(userDetails, wordId);

        WordExample wordExample = new WordExample();
        wordExample.setSentence(exampleDto.getText());
        wordExample.setWord(wordEntity);

        wordEntity.getExamples().add(wordExample);

        wordExampleRepository.save(wordExample);
        wordExampleRepository.flush();

        exampleDto.setId(String.valueOf(wordExample.getId()));

        log.info("Добавлен пример для слова id: {} пользователя id: {}", wordId, userDetails.getUserId());
        return ResponseEntity.ok(exampleDto);
    }

    /**
     * При попытке удалить пример, не принадлежащий указанному wordId (cross-word delete),
     * бросает тот же WordExampleNotFoundException (404) — не 403, чтобы по разнице
     * HTTP-кодов нельзя было перебрать чужие id примеров.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор слова, которому должен принадлежать пример
     * @param exampleId   идентификатор удаляемого примера
     * @param locale      локаль для локализации ответа
     * @return результат операции удаления
     */
    @Transactional
    public ResponseEntity<SuccessApiResponse> deleteWordExample(
            CustomUserDetails userDetails, Long wordId, Long exampleId, Locale locale) {
        findOwnedWord(userDetails, wordId);

        WordExample example = wordExampleRepository.findById(exampleId)
                .orElseThrow(WordExampleNotFoundException::new);

        if (!example.getWord().getId().equals(wordId)) {
            throw new WordExampleNotFoundException();
        }

        wordExampleRepository.delete(example);
        log.info("Удален пример id: {} слова id: {} пользователя id: {}",
                exampleId, wordId, userDetails.getUserId());

        return ResponseEntity.ok(new SuccessApiResponse(true,
                messageSource.getMessage("word.example.delete.success", null, locale)));
    }

    /**
     * Изменяет перевод слова в словаре пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param wordId      идентификатор записи слова в словаре
     * @param request     запрос с новым переводом
     * @return обновлённый перевод
     */
    public ResponseEntity<ChangeTranslationResponse> changeTranslation(CustomUserDetails userDetails, Long wordId, AddTranslationRequest request) {
        Word wordEntity = findOwnedWord(userDetails, wordId);

        wordEntity.setUserLangWord(request.getTranslation());
        wordRepository.save(wordEntity);

        ChangeTranslationResponse response = new ChangeTranslationResponse();
        response.setSuccess(Boolean.TRUE);
        response.setWord(new ChangeTranslationResponse.Word(wordEntity.getStudyLangWord(), request.getTranslation()));

        log.info("Перевод слова id: {} изменён для пользователя id: {}", wordId, userDetails.getUserId());
        return ResponseEntity.ok(response);
    }

    /**
     * Возвращает аудиофайл произношения по идентификатору записи.
     *
     * @param audioId идентификатор аудиозаписи
     * @return бинарные данные аудиофайла
     */
    public ResponseEntity<byte[]> getAudioFileById(Long audioId) {
        log.debug("Запрос аудиофайла по id: {}", audioId);
        WordAudio wordAudio = audioService.findById(audioId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("audio/mpeg"));
        headers.setContentLength(wordAudio.getAudioData().length);

        return new ResponseEntity<>(wordAudio.getAudioData(), headers, HttpStatus.OK);
    }

    private Word findOwnedWord(CustomUserDetails userDetails, Long wordId) {
        return wordRepository.findById(wordId)
                .filter(w -> w.getUserId().equals(userDetails.getUserId()))
                .orElseThrow(WordNotFoundException::new);
    }

    private WordExamplesDto.Example toExampleDto(WordExample wordExample) {
        WordExamplesDto.Example dto = new WordExamplesDto.Example();
        dto.setId(String.valueOf(wordExample.getId()));
        dto.setText(wordExample.getSentence());
        dto.setTranslation(wordExample.getTranslation());
        return dto;
    }
}
