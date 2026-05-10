package com.betgroup.backend.service;

import com.betgroup.backend.cofig.LeaderboardXpProperties;
import com.betgroup.backend.dtos.SuccessApiResponse;
import com.betgroup.backend.dtos.WordState;
import com.betgroup.backend.dtos.study.*;
import com.betgroup.backend.dtos.study.check_request.*;
import com.betgroup.backend.dtos.study.help_request.ListenWordHelpRequest;
import com.betgroup.backend.dtos.study.help_request.ListenWordHelpResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.entities.redis.ExerciseStage;
import com.betgroup.backend.entities.redis.StudySession;
import com.betgroup.backend.entities.redis.StudyWord;
import com.betgroup.backend.exception_handling.NoWordsSelectedException;
import com.betgroup.backend.exception_handling.StudySessionNotFoundException;
import com.betgroup.backend.exception_handling.WordNotFoundException;
import com.betgroup.backend.security.CustomUserDetails;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.Instant;
import java.util.*;

/**
 * Сервис управления процессом изучения слов.
 * Обрабатывает навигацию по экранам обучения, проверку ответов в упражнениях
 * и управление учебными сессиями.
 */
@Service
@Slf4j
public class StudyService {
    private final StudySessionService studySessionService;
    private final ScreenService screenService;
    private final WordsService wordsService;
    private final AudioService audioService;
    private final WordAudioService wordAudioService;
    private final UserDictionaryStatsService userDictionaryStatsService;
    private final LeaderboardService leaderboardService;
    private final LeaderboardXpProperties xpProperties;
    private final MeterRegistry meterRegistry;

    public StudyService(StudySessionService studySessionService,
                        ScreenService screenService,
                        WordsService wordsService,
                        AudioService audioService,
                        WordAudioService wordAudioService,
                        UserDictionaryStatsService userDictionaryStatsService,
                        LeaderboardService leaderboardService,
                        LeaderboardXpProperties xpProperties,
                        MeterRegistry meterRegistry) {
        this.studySessionService = studySessionService;
        this.screenService = screenService;
        this.wordsService = wordsService;
        this.audioService = audioService;
        this.wordAudioService = wordAudioService;
        this.userDictionaryStatsService = userDictionaryStatsService;
        this.leaderboardService = leaderboardService;
        this.xpProperties = xpProperties;
        this.meterRegistry = meterRegistry;
    }

    /**
     * Возвращает следующий экран обучения или повторения для пользователя.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param isRepeat    true если режим повторения, false для изучения новых слов
     * @return следующий экран или информация о завершении сессии
     */
    public ResponseEntity<?> getNextScreen(CustomUserDetails userDetails, boolean isRepeat) {
        Optional<StudySession> sessionOptional = studySessionService.getStudySessionByUserId(userDetails.getUserId());

        if (sessionOptional.isPresent() && sessionOptional.get().isRepeat() != isRepeat) {
            log.info("Сессия пользователя id: {} сброшена из-за смены режима: {} → {}",
                    userDetails.getUserId(),
                    sessionOptional.get().isRepeat() ? "repeat" : "study",
                    isRepeat ? "repeat" : "study");
            studySessionService.remove(userDetails.getUserId());
            sessionOptional = Optional.empty();
        }

        StudySession session;
        if (sessionOptional.isEmpty()) {
            if (!isWordsToStudy(userDetails, isRepeat)){
                log.info("Нет слов для {} пользователя id: {}", isRepeat ? "повторения" : "изучения", userDetails.getUserId());
                return ResponseEntity.ok(new MainScreenResponse());
            }

            session = createStudySession(userDetails, isRepeat);
            studySessionService.save(session);
            meterRegistry.counter("widevocab.study.session.started",
                    "study_lang", userDetails.getStudyLanguage(),
                    "mode", isRepeat ? "repeat" : "study").increment();
            log.info("Создана {} сессия для пользователя id: {}", isRepeat ? "сессия повторения" : "учебная сессия", userDetails.getUserId());
        }else{
            session = sessionOptional.get();
        }

        ExerciseStage exerciseStage = session.getCurrentStage();
        log.debug("Текущий этап: {} для пользователя id: {}", exerciseStage, userDetails.getUserId());

        if (exerciseStage == ExerciseStage.RESULT){
            int wordsCount = session.getStudyWords().size();
            int correctAnswersCount = session.getCorrectAnswersCount();
            int mistakesCount = session.getMistakesCount();
            int cleanCorrect = Math.max(correctAnswersCount - mistakesCount, 0);

            int newWordsCount = 0;
            int masteryCount = 0;
            int dailyGoalAmount = 0;

            for (StudyWord studyWord : session.getStudyWords()) {
                if (!isRepeat){
                    int learnXp = userDictionaryStatsService.learnWord(userDetails.getUserId(),
                            userDetails.getStudyLanguage(), userDetails.getNativeLanguage());
                    if (learnXp > 0) {
                        dailyGoalAmount = learnXp;
                    }
                    StatusChangeXp result = changeWordStatus(userDetails, studyWord, WordStatus.LEARNING);
                    if (result.type() == StatusChangeXp.Type.TO_LEARNING) {
                        newWordsCount++;
                    }
                }else{
                    StatusChangeXp result = changeWordStatus(userDetails, studyWord, WordStatus.LEARNED);
                    if (result.type() == StatusChangeXp.Type.REVIEWED_AND_MASTERED) {
                        masteryCount++;
                    }
                }
                meterRegistry.counter("widevocab.study.word.progressed",
                        "study_lang", userDetails.getStudyLanguage(),
                        "mode", isRepeat ? "repeat" : "study").increment();
            }

            LeaderboardService.SessionXpBreakdown sessionXp =
                    leaderboardService.awardSessionXp(userDetails.getUserId(), session);
            boolean perfectBonus = sessionXp.perfectBonus() > 0;

            List<XpBreakdownItem> xpBreakdown = buildXpBreakdown(
                    isRepeat, cleanCorrect, wordsCount, newWordsCount, masteryCount,
                    sessionXp.correctAnswers(), sessionXp.perfectBonus(), dailyGoalAmount);
            int earnedXp = xpBreakdown.stream().mapToInt(XpBreakdownItem::amount).sum();
            ResultState resultState = ResultState.from(isRepeat, mistakesCount);

            studySessionService.remove(userDetails.getUserId());
            meterRegistry.counter("widevocab.study.session.completed",
                    "study_lang", userDetails.getStudyLanguage(),
                    "mode", isRepeat ? "repeat" : "study").increment();
            log.info("Сессия завершена для пользователя id: {}, {} слов обработано, XP={}",
                    userDetails.getUserId(), wordsCount, earnedXp);

            return ResponseEntity.ok(new ResultResponse(
                    resultState, earnedXp, perfectBonus,
                    correctAnswersCount, cleanCorrect, mistakesCount, wordsCount, xpBreakdown));
        }

        return switch (exerciseStage){
            case ADD_WORD -> ResponseEntity.ok(screenService.getAddWord(userDetails));
            case REMEMBER_WORD -> ResponseEntity.ok(screenService.getRememberWord(session));
            case CHOOSE_ANSWER -> ResponseEntity.ok(screenService.getChooseAnswer(session));
            case SPELLING_INPUT -> ResponseEntity.ok(screenService.getSpellingInput(session));
            case LISTEN_WORD -> ResponseEntity.ok(screenService.getListenWord(session));
            case MAKE_PAIRS -> ResponseEntity.ok(screenService.getMakePairs(session));
            case RESULT, MAIN -> ResponseEntity.ok(new MainScreenResponse());
        };
    }

    private boolean isWordsToStudy(CustomUserDetails userDetails, boolean isRepeat) {
        if(isRepeat){
            return !screenService.getListWordDtos(userDetails, "repeat", 0).isEmpty();
        }else{
            return !screenService.getListWordDtos(userDetails, WordState.NEW.toValue(), 0).isEmpty();
        }
    }

    private StudySession createStudySession(CustomUserDetails userDetails, boolean isRepeat) {
        StudySession session = new StudySession();
        session.setUserId(userDetails.getUserId());
        session.setStudyLanguage(userDetails.getStudyLanguage());
        session.setNativeLanguage(userDetails.getNativeLanguage());
        session.setRepeat(isRepeat);

        if (!isRepeat) {
            session.setCurrentStage(ExerciseStage.ADD_WORD);
        }else{
            session.setCurrentStage(ExerciseStage.CHOOSE_ANSWER);

            List<WordDto> wordDtos = screenService.getListWordDtos(userDetails, "repeat", 0);
            if (wordDtos.isEmpty()) {
                throw new NoWordsSelectedException();
            }
            addWordsToStudySession(session, wordDtos);
        }


        return session;
    }

    private void addWordsToStudySession(StudySession session, List<WordDto> wordDtos) {
        for (WordDto wordDto : wordDtos) {
            Word savedWord = wordsService.findByIdForUser(
                    session.getUserId(), wordDto.getWordId(),
                    session.getStudyLanguage(), session.getNativeLanguage()
            ).orElseThrow(WordNotFoundException::new);

            try {
                wordAudioService.ensureAudio(savedWord);
            } catch (Exception e) {
                log.warn("Не удалось сгенерировать аудио для слова id: {}, сессия продолжится без аудио для этого слова", savedWord.getId(), e);
            }

            StudyWord studyWord = new StudyWord();
            studyWord.setWordId(savedWord.getId());
            studyWord.setWord(savedWord.getStudyLangWord());
            studyWord.setTranslation(savedWord.getUserLangWord());
            studyWord.setAudioId(savedWord.getWordAudio() != null ? savedWord.getWordAudio().getId() : null);

            session.getStudyWords().add(studyWord);
        }
    }

    /**
     * Собирает упорядоченный xpBreakdown. Элементы с amount == 0 не включаются.
     *
     * @param isRepeat               режим сессии (true — repeat, false — study)
     * @param cleanCorrect           «чистые» правильные ответы (max(correct - mistakes, 0))
     * @param wordsCount             количество слов в сессии (используется для reviewed_words.count)
     * @param newWordsCount          количество слов, перешедших NEW → LEARNING (только study-mode)
     * @param masteryCount           количество слов, перешедших в LEARNED (mastery в repeat-mode)
     * @param correctAnswersAmount   XP за правильные ответы (cleanCorrect × perCorrectAnswer)
     * @param perfectSessionAmount   XP за сессию без ошибок (perfectSession при mistakes == 0 && cleanCorrect > 0)
     * @param dailyGoalAmount        XP за закрытие дневной цели (только study-mode, idempotent по goal_met_date)
     * @return упорядоченный список элементов breakdown
     */
    private List<XpBreakdownItem> buildXpBreakdown(boolean isRepeat,
                                                   int cleanCorrect,
                                                   int wordsCount,
                                                   int newWordsCount,
                                                   int masteryCount,
                                                   int correctAnswersAmount,
                                                   int perfectSessionAmount,
                                                   int dailyGoalAmount) {
        List<XpBreakdownItem> breakdown = new ArrayList<>(6);

        if (correctAnswersAmount > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.CORRECT_ANSWERS,
                    correctAnswersAmount, cleanCorrect, xpProperties.getPerCorrectAnswer()));
        }
        if (!isRepeat && newWordsCount > 0) {
            int amount = newWordsCount * xpProperties.getWordToLearning();
            breakdown.add(new XpBreakdownItem(XpBreakdownType.NEW_WORDS,
                    amount, newWordsCount, xpProperties.getWordToLearning()));
        }
        if (isRepeat && wordsCount > 0) {
            int amount = wordsCount * xpProperties.getWordReviewed();
            breakdown.add(new XpBreakdownItem(XpBreakdownType.REVIEWED_WORDS,
                    amount, wordsCount, xpProperties.getWordReviewed()));
        }
        if (masteryCount > 0) {
            int amount = masteryCount * xpProperties.getWordMastered();
            breakdown.add(new XpBreakdownItem(XpBreakdownType.WORD_MASTERED,
                    amount, masteryCount, xpProperties.getWordMastered()));
        }
        if (perfectSessionAmount > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.PERFECT_SESSION,
                    perfectSessionAmount, null, null));
        }
        if (dailyGoalAmount > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.DAILY_GOAL,
                    dailyGoalAmount, null, null));
        }

        return breakdown;
    }

    /**
     * Меняет статус слова и начисляет XP за соответствующие вехи.
     * Возвращает {@link StatusChangeXp} с типом начисления и фактической суммой.
     * <ul>
     *   <li>{@link StatusChangeXp.Type#TO_LEARNING} — первый перевод в LEARNING (repeatCount == 0, status = LEARNING)</li>
     *   <li>{@link StatusChangeXp.Type#REVIEWED} — repeat-сессия, повторение слова (status = LEARNED, repeatCount после инкремента &lt; 9)</li>
     *   <li>{@link StatusChangeXp.Type#REVIEWED_AND_MASTERED} — repeat-сессия, при достижении repeatCount == 9 (mastery)</li>
     *   <li>{@link StatusChangeXp.Type#NONE} — статус сменили, но XP-вехи не достигли (например, повторный study на уже LEARNING-слове)</li>
     * </ul>
     */
    private StatusChangeXp changeWordStatus(CustomUserDetails userDetails, StudyWord word, WordStatus status) {
        Word entity = wordsService.findByIdForUser(
                userDetails.getUserId(), word.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean firstLearningTransition = entity.getRepeatCount() == 0 && status == WordStatus.LEARNING;

        entity.setRepeatCount(entity.getRepeatCount() + 1);
        entity.setLastTraining(Instant.now());
        entity.setStatus(status);

        wordsService.save(entity);

        if (firstLearningTransition) {
            int xp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordToLearning(),
                    "NEW→LEARNING wordId=" + entity.getId());
            return new StatusChangeXp(StatusChangeXp.Type.TO_LEARNING, xp);
        }

        if (status == WordStatus.LEARNED) {
            int reviewedXp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordReviewed(),
                    "REVIEWED wordId=" + entity.getId());
            boolean masteryReached = entity.getRepeatCount() == 9;
            if (masteryReached) {
                int masteryXp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordMastered(),
                        "MASTERED wordId=" + entity.getId());
                return new StatusChangeXp(StatusChangeXp.Type.REVIEWED_AND_MASTERED, reviewedXp + masteryXp);
            }
            return new StatusChangeXp(StatusChangeXp.Type.REVIEWED, reviewedXp);
        }

        return StatusChangeXp.none();
    }

    /**
     * Результат смены статуса слова: тип XP-вехи и фактически начисленный XP.
     * Используется StudyService для сборки xpBreakdown[] на стадии RESULT.
     *
     * @param type   достигнутая XP-веха
     * @param amount сумма начисленного XP (0, если recordXp упал или type == NONE)
     */
    public record StatusChangeXp(Type type, int amount) {

        public enum Type {
            NONE,
            TO_LEARNING,
            REVIEWED,
            REVIEWED_AND_MASTERED
        }

        public static StatusChangeXp none() {
            return new StatusChangeXp(Type.NONE, 0);
        }
    }

    /**
     * Обёртка над {@link LeaderboardService#recordXp} с try-catch WARN — падение не ломает
     * учебный флоу. Возвращает фактически начисленный XP (0 при ошибке).
     */
    private int safeRecordXp(Long userId, int points, String context) {
        try {
            return leaderboardService.recordXp(userId, points);
        } catch (Exception e) {
            log.warn("XP не начислен userId={}, context={}", userId, context, e);
            return 0;
        }
    }

    /**
     * Добавляет выбранные пользователем слова в учебную сессию.
     *
     * @param userDetails   данные аутентифицированного пользователя
     * @param selectedWords запрос с выбранными словами
     * @return результат добавления
     */
    public ResponseEntity<?> addWordsToStudy(CustomUserDetails userDetails, SelectedWordsRequest selectedWords) {
        if (selectedWords.getSelectedWords().isEmpty()){
            throw new NoWordsSelectedException();
        }

        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        session.setCurrentStage(ExerciseStage.REMEMBER_WORD);

        List<WordDto> selectedWordDtos = selectedWords.getSelectedWords();
        addWordsToStudySession(session, selectedWordDtos);

        studySessionService.save(session);

        log.info("Добавлено {} слов на изучение для пользователя id: {}", selectedWordDtos.size(), userDetails.getUserId());
        return ResponseEntity.ok(new SuccessApiResponse(true));
    }

    private ExerciseStage getNewExerciseStage(ExerciseStage oldStage, boolean isRepeat) {
        ExerciseStage[] studyStages = ExerciseStage.values();
        ExerciseStage[] repeatStages = new ExerciseStage[]{
                ExerciseStage.CHOOSE_ANSWER, ExerciseStage.SPELLING_INPUT, ExerciseStage.RESULT, ExerciseStage.MAIN
        };

        ExerciseStage[] targetStages = isRepeat ? repeatStages : studyStages;

        for (int i = 0; i < targetStages.length - 1; i++) {
            if (targetStages[i] == oldStage) {
                return targetStages[i + 1];
            }
        }

        return ExerciseStage.MAIN;
    }

    private void processWordExercise(StudySession session, Long wordId, boolean check){
        if (check){
            session.getCurrentCompletedWords().add(wordId);

            if (isCheckingStage(session.getCurrentStage())) {
                session.setCorrectAnswersCount(session.getCorrectAnswersCount() + 1);
            }

            if (session.getCurrentCompletedWords().size() == session.getStudyWords().size()){
                session.getCurrentCompletedWords().clear();
                ExerciseStage newStage = getNewExerciseStage(session.getCurrentStage(), session.isRepeat());
                log.debug("Переход с этапа {} на {} для пользователя id: {}", session.getCurrentStage(), newStage, session.getUserId());
                session.setCurrentStage(newStage);
            }
        } else {
            session.setMistakesCount(session.getMistakesCount() + 1);
        }
        studySessionService.save(session);
    }

    /**
     * Возвращает true, если текущий этап — проверочный (CHOOSE_ANSWER, SPELLING_INPUT,
     * LISTEN_WORD, MAKE_PAIRS). REMEMBER_WORD и ADD_WORD не считаются проверочными:
     * на них check безусловно true, это не даёт основания начислять XP.
     */
    private boolean isCheckingStage(ExerciseStage stage) {
        return stage == ExerciseStage.CHOOSE_ANSWER
                || stage == ExerciseStage.SPELLING_INPUT
                || stage == ExerciseStage.LISTEN_WORD
                || stage == ExerciseStage.MAKE_PAIRS;
    }

    /**
     * Нормализует строку для сравнения ответа: NFC + lowercase в Locale.ROOT.
     * NFC объединяет разложенные диакритические знаки (e + U+0301) с precomposed
     * формой (U+00E9), Locale.ROOT снимает зависимость от системного локаля.
     *
     * @return нормализованная строка в lowercase
     */
    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT);
    }

    /**
     * Проверяет ответ в упражнении «Выбрать ответ».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с выбранным вариантом
     * @return результат проверки
     */
    public ResponseEntity<?> checkChooseAnswer(CustomUserDetails userDetails, ChooseAnswerCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getUserLangWord().equalsIgnoreCase(request.getSelectedOptions());
        String rightOption = wordEntity.getUserLangWord();

        processWordExercise(session, wordEntity.getId(), check);
        recordCheck("choose_answer", check);

        log.debug("Проверка «Выбрать ответ» для wordId={}: {}", request.getWordId(), check ? "верно" : "неверно");
        ChooseAnswerCheckResponse response = new ChooseAnswerCheckResponse(check, rightOption);
        return ResponseEntity.ok(response);
    }

    /**
     * Проверяет ответ в упражнении «Ввод написания».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с введённым написанием
     * @return результат проверки
     */
    public ResponseEntity<?> checkSpellingInput(CustomUserDetails userDetails, SpellingInputCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getStudyLangWord().toLowerCase().startsWith((request.getCurrentInput() + request.getNextLetter()).toLowerCase());
        String word = wordEntity.getStudyLangWord();

        if ((request.getCurrentInput() + request.getNextLetter()).length() == word.length()){
            processWordExercise(session, wordEntity.getId(), check);
            recordCheck("spelling_input", check);
        }

        return ResponseEntity.ok(new StatusResponse(check));
    }

    /**
     * Проверяет ответ в упражнении «Прослушать слово».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с ответом после прослушивания
     * @return результат проверки
     */
    public ResponseEntity<?> checkListenWord(CustomUserDetails userDetails, ListenWordCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word word = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean check = normalize(word.getStudyLangWord()).equals(normalize(request.getText()));

        processWordExercise(session, word.getId(), check);
        recordCheck("listen_word", check);
        return ResponseEntity.ok(new StatusResponse(check));
    }

    /**
     * Проверяет ответ в упражнении «Составить пары».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с составленной парой
     * @return результат проверки
     */
    public ResponseEntity<?> checkMakePairs(CustomUserDetails userDetails, MakePairsCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean check = wordEntity.getUserLangWord().equalsIgnoreCase(request.getTranslation());

        processWordExercise(session, wordEntity.getId(), check);
        recordCheck("make_pairs", check);
        return ResponseEntity.ok(new StatusResponse(check));
    }

    /**
     * Возвращает следующий список слов для выбора пользователем.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @return список слов для добавления на изучение и признак наличия следующих слов
     */
    public AddWordListResponse getNextList(CustomUserDetails userDetails) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        session.setSkippedWordBatches(session.getSkippedWordBatches() + 1);
        studySessionService.save(session);

        AddWordListResponse response = screenService.getAddWordList(userDetails, WordState.NEW.toValue(), session.getSkippedWordBatches());
        log.debug("Следующий список слов для пользователя id: {}, батч: {}", userDetails.getUserId(), session.getSkippedWordBatches());

        return response;
    }

    /**
     * Проверяет ответ в упражнении «Вспомнить слово».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с ответом
     * @return результат проверки
     */
    public ResponseEntity<?> checkRememberWord(CustomUserDetails userDetails, RememberWordCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId()).orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        processWordExercise(session, wordEntity.getId(), true);

        return ResponseEntity.ok(new StatusResponse(true));
    }

    private void recordCheck(String exercise, boolean correct) {
        meterRegistry.counter("widevocab.exercise.check",
                "exercise", exercise,
                "outcome", correct ? "correct" : "wrong").increment();
    }

    /**
     * Возвращает подсказку для упражнения «Прослушать слово».
     *
     * @param request запрос с идентификатором аудиозаписи
     * @return подсказка с текстом слова
     */
    public ResponseEntity<?> getListenWordHelp(ListenWordHelpRequest request) {
        log.debug("Запрос подсказки для слова: {}", request.getWord());
        return ResponseEntity.ok(new ListenWordHelpResponse(request.getWord()));
    }
}
