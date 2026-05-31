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
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class StudyService {
    private final StudySessionService studySessionService;
    private final ScreenService screenService;
    private final WordsService wordsService;
    private final WordAudioService wordAudioService;
    private final UserDictionaryStatsService userDictionaryStatsService;
    private final LeaderboardService leaderboardService;
    private final LeaderboardXpProperties xpProperties;
    private final MeterRegistry meterRegistry;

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
            int dailyGoalAmount = 0;
            List<WordSessionOutcome> outcomes = new ArrayList<>(wordsCount);

            for (StudyWord studyWord : session.getStudyWords()) {
                if (!isRepeat){
                    int learnXp = userDictionaryStatsService.learnWord(userDetails.getUserId(),
                            userDetails.getStudyLanguage(), userDetails.getNativeLanguage());
                    if (learnXp > 0) {
                        dailyGoalAmount = learnXp;
                    }
                }
                outcomes.add(applyWordOutcome(userDetails, studyWord, session));
                meterRegistry.counter("widevocab.study.word.progressed",
                        "study_lang", userDetails.getStudyLanguage(),
                        "mode", isRepeat ? "repeat" : "study").increment();
            }

            LeaderboardService.SessionXpBreakdown sessionXp =
                    leaderboardService.awardSessionXp(userDetails.getUserId(), session);
            boolean perfectBonus = sessionXp.perfectBonus() > 0;

            int perfect = (int) outcomes.stream().filter(outcome -> outcome.tier() == WordTier.PERFECT).count();
            int clean = (int) outcomes.stream().filter(outcome -> outcome.tier() == WordTier.CLEAN).count();
            int acceptable = (int) outcomes.stream().filter(outcome -> outcome.tier() == WordTier.ACCEPTABLE).count();
            int dirty = (int) outcomes.stream().filter(outcome -> outcome.tier() == WordTier.DIRTY).count();

            List<XpBreakdownItem> xpBreakdown = buildXpBreakdown(outcomes, sessionXp, dailyGoalAmount);
            int earnedXp = xpBreakdown.stream().mapToInt(XpBreakdownItem::amount).sum();
            ResultState resultState = ResultState.from(isRepeat, session.totalMistakeStageEvents() == 0);

            studySessionService.remove(userDetails.getUserId());
            meterRegistry.counter("widevocab.study.session.completed",
                    "study_lang", userDetails.getStudyLanguage(),
                    "mode", isRepeat ? "repeat" : "study").increment();
            log.info("Сессия завершена для пользователя id: {}, {} слов обработано, XP={}",
                    userDetails.getUserId(), wordsCount, earnedXp);

            return ResponseEntity.ok(new ResultResponse(
                    resultState, earnedXp, perfectBonus, wordsCount,
                    perfect, clean, acceptable, dirty, xpBreakdown));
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
     * Собирает упорядоченный список параметров полученного опыта из per-word outcomes и session-бонуса.
     * Элементы с amount == 0 не включаются. Порядок: new_words, reviewed_words,
     * word_mastered, perfect_session, good_session, daily_goal.
     *
     * @param outcomes        per-word итоги сессии (источник градиентного XP и вех)
     * @param sessionXp       session-бонус (perfect|good, взаимоисключающе)
     * @param dailyGoalAmount XP за закрытие дневной цели (только study; 0, если не закрыта)
     * @return упорядоченный список элементов breakdown
     */
    private List<XpBreakdownItem> buildXpBreakdown(List<WordSessionOutcome> outcomes,
                                                   LeaderboardService.SessionXpBreakdown sessionXp,
                                                   int dailyGoalAmount) {
        List<XpBreakdownItem> breakdown = new ArrayList<>(6);

        int newWordsXp = sumXpByMilestone(outcomes, WordSessionOutcome.Milestone.TO_LEARNING);
        if (newWordsXp > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.NEW_WORDS, newWordsXp, null, null));
        }

        int masteredCount = (int) outcomes.stream()
                .filter(o -> o.milestone() == WordSessionOutcome.Milestone.REVIEWED_AND_MASTERED)
                .count();
        int reviewedWordsXp = sumXpByMilestone(outcomes, WordSessionOutcome.Milestone.REVIEWED)
                + masteredCount * xpProperties.getWordReviewed();

        if (reviewedWordsXp > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.REVIEWED_WORDS, reviewedWordsXp, null, null));
        }

        if (masteredCount > 0) {
            int amount = masteredCount * xpProperties.getWordMastered();
            breakdown.add(new XpBreakdownItem(XpBreakdownType.WORD_MASTERED,
                    amount, masteredCount, xpProperties.getWordMastered()));
        }

        if (sessionXp.perfectBonus() > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.PERFECT_SESSION,
                    sessionXp.perfectBonus(), null, null));
        }

        if (sessionXp.goodBonus() > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.GOOD_SESSION,
                    sessionXp.goodBonus(), null, null));
        }

        if (dailyGoalAmount > 0) {
            breakdown.add(new XpBreakdownItem(XpBreakdownType.DAILY_GOAL,
                    dailyGoalAmount, null, null));
        }

        return breakdown;
    }

    /**
     * Суммирует per-word {@code xpAwarded} по слов с заданной вехой.
     *
     * @param outcomes  per-word итоги сессии
     * @param milestone веха, по которой агрегируется XP
     * @return сумма xpAwarded по словам с этой вехой
     */
    private int sumXpByMilestone(List<WordSessionOutcome> outcomes, WordSessionOutcome.Milestone milestone) {
        return outcomes.stream()
                .filter(o -> o.milestone() == milestone)
                .mapToInt(WordSessionOutcome::xpAwarded)
                .sum();
    }

    /**
     * Применяет итог слова в сессии: решает судьбу слова по числу промах-стадий,
     * мутирует статус/repeatCount, начисляет per-word XP и возвращает {@link WordSessionOutcome}.
     * Заменяет прежний {@code changeWordStatus} — целевой статус больше не передаётся,
     * он вычисляется внутри по моде сессии и качеству прохождения.
     * <ul>
     *   <li><b>study</b> (!isRepeat): всегда NEW→LEARNING, repeatCount += 1. Откат на первом
     *       знакомстве педагогически некорректен. За первый переход NEW→LEARNING — XP
     *       15 (0–1 промах-стадия), 10 (2), 0 (3+).</li>
     *   <li><b>repeat</b> (isRepeat): 0 промахов → advance (repeatCount += 1, LEARNED, +10;
     *       при repeatCount == 9 ещё mastery +50); 1 → hold (LEARNING, rc без изменений, +5);
     *       2+ → demote (LEARNING, rc = max(rc − 1, 1), 0).</li>
     * </ul>
     * {@code lastTraining = now} во всех ветках.
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param word        слово сессии
     * @param session     завершаемая сессия (источник числа промах-стадий слова)
     * @return заполненный итог слова (before/after, tier, milestone, xpAwarded)
     */
    private WordSessionOutcome applyWordOutcome(CustomUserDetails userDetails, StudyWord word, StudySession session) {
        Word entity = wordsService.findByIdForUser(
                userDetails.getUserId(), word.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        int mistakeStages = session.mistakeStagesFor(entity.getId());
        WordStatus statusBefore = entity.getStatus();
        int rcBefore = entity.getRepeatCount();
        entity.setLastTraining(Instant.now());

        if (session.isRepeat()) {
            return applyRepeatOutcome(userDetails, entity, mistakeStages, statusBefore, rcBefore);
        }
        return applyStudyOutcome(userDetails, entity, mistakeStages, statusBefore, rcBefore);
    }

    /**
     * Repeat-ветка {@link #applyWordOutcome}: advance / hold / demote по числу промах-стадий.
     */
    private WordSessionOutcome applyRepeatOutcome(CustomUserDetails userDetails, Word entity,
                                                  int mistakeStages, WordStatus statusBefore, int rcBefore) {
        if (mistakeStages == 0) {                                   // advance
            entity.setRepeatCount(rcBefore + 1);
            entity.setStatus(WordStatus.LEARNED);
            wordsService.save(entity);
            int reviewedXp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordReviewed(),
                    "REVIEWED wordId=" + entity.getId());
            if (entity.getRepeatCount() == 9) {
                int masteryXp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordMastered(),
                        "MASTERED wordId=" + entity.getId());
                return outcome(entity, mistakeStages, statusBefore, rcBefore,
                        WordSessionOutcome.Milestone.REVIEWED_AND_MASTERED, reviewedXp + masteryXp);
            }
            return outcome(entity, mistakeStages, statusBefore, rcBefore,
                    WordSessionOutcome.Milestone.REVIEWED, reviewedXp);
        }
        if (mistakeStages == 1) {                                   // hold
            entity.setStatus(WordStatus.LEARNING);
            wordsService.save(entity);
            int heldXp = safeRecordXp(userDetails.getUserId(), xpProperties.getWordReviewedHeld(),
                    "HELD wordId=" + entity.getId());
            return outcome(entity, mistakeStages, statusBefore, rcBefore,
                    WordSessionOutcome.Milestone.REVIEWED, heldXp);
        }
        entity.setRepeatCount(Math.max(rcBefore - 1, 1));           // demote
        entity.setStatus(WordStatus.LEARNING);
        wordsService.save(entity);
        return outcome(entity, mistakeStages, statusBefore, rcBefore,
                WordSessionOutcome.Milestone.NONE, 0);
    }

    /**
     * Study-ветка {@link #applyWordOutcome}: всегда NEW→LEARNING, XP за первый переход
     * 15/15/10/0 по числу промах-стадий (0/1/2/3+).
     */
    private WordSessionOutcome applyStudyOutcome(CustomUserDetails userDetails, Word entity,
                                                 int mistakeStages, WordStatus statusBefore, int rcBefore) {
        boolean firstLearning = rcBefore == 0;
        entity.setRepeatCount(rcBefore + 1);
        entity.setStatus(WordStatus.LEARNING);
        wordsService.save(entity);
        if (firstLearning) {
            int amount = mistakeStages <= 1 ? xpProperties.getWordToLearning()
                    : mistakeStages == 2 ? xpProperties.getWordToLearningReduced() : 0;
            int xp = amount > 0
                    ? safeRecordXp(userDetails.getUserId(), amount, "TO_LEARNING wordId=" + entity.getId())
                    : 0;
            return outcome(entity, mistakeStages, statusBefore, rcBefore,
                    WordSessionOutcome.Milestone.TO_LEARNING, xp);
        }
        return outcome(entity, mistakeStages, statusBefore, rcBefore,
                WordSessionOutcome.Milestone.NONE, 0);
    }

    /**
     * Собирает {@link WordSessionOutcome} из текущего состояния слова (after-значения
     * читаются из {@code entity} после мутации).
     */
    private WordSessionOutcome outcome(Word entity, int mistakeStages, WordStatus statusBefore, int rcBefore,
                                       WordSessionOutcome.Milestone milestone, int xpAwarded) {
        return new WordSessionOutcome(entity.getId(), mistakeStages, WordTier.from(mistakeStages),
                statusBefore, entity.getStatus(), rcBefore, entity.getRepeatCount(), milestone, xpAwarded);
    }

    /**
     * Итог одного слова в сессии — единственный источник для per-word XP, тир-счётчиков
     * на RESULT и (в будущем, аддитивно) per-word аналитики. Считается ровно один раз на
     * слово в {@link #applyWordOutcome}. Заменяет прежний {@code StatusChangeXp}.
     *
     * @param wordId            идентификатор записи слова
     * @param mistakeStages     число проверочных стадий с промахом (0..N)
     * @param tier              тир качества (функция mistakeStages)
     * @param statusBefore      статус слова до применения итога
     * @param statusAfter       статус слова после применения итога
     * @param repeatCountBefore repeatCount до применения итога
     * @param repeatCountAfter  repeatCount после применения итога
     * @param milestone         достигнутая XP-веха (определяет строку xpBreakdown)
     * @param xpAwarded         фактически начисленный per-word XP (0 при ошибке recordXp или DIRTY/demote)
     */
    public record WordSessionOutcome(
            Long wordId, int mistakeStages, WordTier tier,
            WordStatus statusBefore, WordStatus statusAfter,
            int repeatCountBefore, int repeatCountAfter,
            Milestone milestone, int xpAwarded) {

        /** XP-веха слова — определяет, в какую строку xpBreakdown попадёт его XP. */
        public enum Milestone { NONE, TO_LEARNING, REVIEWED, REVIEWED_AND_MASTERED }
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

    /**
     * Обрабатывает один ответ в проверочном упражнении: фиксирует промах-маркер и,
     * при верном ответе, продвигает прогресс этапа.
     *
     * @param session      учебная сессия
     * @param wordId       идентификатор записи слова
     * @param correct      верен ли ответ (эталон сервера для choose/listen/make_pairs;
     *                     всегда true для spelling — фронт валидирует локально)
     * @param mistakeCount число неверных попыток с фронта (для spelling; иначе 0)
     */
    private void processWordExercise(StudySession session, Long wordId, boolean correct, int mistakeCount){
        boolean dirty = !correct || mistakeCount > 0;
        if (dirty && isCheckingStage(session.getCurrentStage())) {
            session.getMistakeMarkers().add(
                    new StudySession.MistakeMarker(wordId, session.getCurrentStage()));
        }

        if (correct){
            session.getCurrentCompletedWords().add(wordId);

            if (session.getCurrentCompletedWords().size() == session.getStudyWords().size()){
                session.getCurrentCompletedWords().clear();
                ExerciseStage newStage = getNewExerciseStage(session.getCurrentStage(), session.isRepeat());
                log.debug("Переход с этапа {} на {} для пользователя id: {}", session.getCurrentStage(), newStage, session.getUserId());
                session.setCurrentStage(newStage);
            }
        }
        studySessionService.save(session);
    }

    /**
     * Возвращает true, если текущий этап — проверочный (CHOOSE_ANSWER, SPELLING_INPUT,
     * LISTEN_WORD, MAKE_PAIRS). REMEMBER_WORD и ADD_WORD не считаются проверочными:
     * на них промах-маркеры не ставятся.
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

        processWordExercise(session, wordEntity.getId(), check, request.getMistakeCount());
        recordCheck("choose_answer", check);

        log.debug("Проверка «Выбрать ответ» для wordId={}: {}", request.getWordId(), check ? "верно" : "неверно");
        ChooseAnswerCheckResponse response = new ChooseAnswerCheckResponse(check, rightOption);
        return ResponseEntity.ok(response);
    }

    /**
     * Проверяет ответ в упражнении «Ввод написания».
     *
     * @param userDetails данные аутентифицированного пользователя
     * @param request     запрос с целым собранным словом
     * @return результат проверки
     */
    public ResponseEntity<?> checkSpellingInput(CustomUserDetails userDetails, SpellingInputCheckRequest request) {
        StudySession session = studySessionService.getStudySessionByUserId(userDetails.getUserId())
                .orElseThrow(StudySessionNotFoundException::new);
        Word wordEntity = wordsService.findByIdForUser(
                userDetails.getUserId(), request.getWordId(),
                userDetails.getStudyLanguage(), userDetails.getNativeLanguage()
        ).orElseThrow(WordNotFoundException::new);

        boolean check = normalize(wordEntity.getStudyLangWord()).equals(normalize(request.getText()));

        processWordExercise(session, wordEntity.getId(), check, request.getMistakeCount());
        recordCheck("spelling_input", check);

        log.debug("Проверка «Ввод написания» для wordId={}: {}", request.getWordId(), check ? "верно" : "неверно");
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

        processWordExercise(session, word.getId(), check, request.getMistakeCount());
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

        processWordExercise(session, wordEntity.getId(), check, request.getMistakeCount());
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

        processWordExercise(session, wordEntity.getId(), true, 0);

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
