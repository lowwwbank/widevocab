package com.betgroup.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.NoSuchMessageException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.*;

/**
 * Сервис переводов интерфейса.
 * Возвращает набор ключей и значений для локализации фронтенда на указанный язык.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TranslationService {
    private final AuthValidationService authValidationService;
    private final MessageSource messageSource;
    private static final List<String> TRANSLATION_KEYS = List.of(
            "account.setting",
            "account.exit",
            "account.delete",
            "account.name",
            "account.password",
            "account.email",
            "account.userId",
            "account.login",
            "account.register",
            "account.edit",
            "account.edit.button",
            "account.edit.language",
            "account.edit.save",
            "widget.FindOrAddWord.notFound",
            "widget.FindOrAddWord.enterTranslation",
            "widget.PersonalDictionary.example.input.placeholder",
            "widget.PersonalDictionary.popup.delete.cancel",
            "widget.PersonalDictionary.button.addExample",
            "widget.PersonalDictionary.learned",
            "widget.PersonalDictionary.learning",
            "widget.PersonalDictionary.new",
            "account.auth.login",
            "account.auth.register",
            "account.auth.forgotPassword",
            "account.auth.field.name",
            "account.auth.field.email",
            "account.auth.field.password",
            "account.auth.button.createAccount",
            "account.auth.checkbox.agreeTerms",
            "account.auth.password.minLength",
            "account.auth.password.hasDigit",
            "account.auth.password.hasUppercase",
            "account.auth.password.hasLowercase",
            "widget.WordStudyStatus.title",
            "widget.WordStudyStatus.studiedToday",
            "widget.WordStudyStatus.inDictionary",
            "widget.WordStudyStatus.totalLearned",
            "widget.WordStudyStatus.AvgPacePerDay",
            "widget.WordStudyStatus.wordsToRepeat",
            "widget.LetsGetStarted.title",
            "widget.LetsGetStarted.description",
            "widget.LetsGetStarted.buttons.learnWords",
            "widget.LetsGetStarted.buttons.repeatWords",
            "widget.LetsGetStarted.buttons.findOutMore",
            "widget.LetsGetStarted.buttons.lastTraining",
            "widget.FindOrAddWord.title",
            "widget.FindOrAddWord.field.word",
            "widget.FindOrAddWord.resultSearch",
            "widget.FindOrAddWord.addTranslation",
            "widget.PersonalDictionary.title",
            "widget.PersonalDictionary.selectWord",
            "widget.PersonalDictionary.selectAll",
            "widget.PersonalDictionary.wordsCount",
            "widget.PersonalDictionary.sort.newFirst",
            "widget.PersonalDictionary.sort.newLast",
            "widget.PersonalDictionary.sort.needRepetition",
            "widget.PersonalDictionary.sort.learned",
            "widget.PersonalDictionary.sort.fromAZ",
            "widget.PersonalDictionary.sort.fromZA",
            "widget.PersonalDictionary.showMore",
            "widget.PersonalDictionary.popup.status.learning",
            "widget.PersonalDictionary.popup.status.stadied",
            "widget.PersonalDictionary.popup.delete.confirm",
            "widget.PersonalDictionary.popup.delete.word",
            "widget.PersonalDictionary.popup.examplesUse",
            "widget.PersonalDictionary.popup.notExamplesUse",
            "widget.PersonalDictionary.popup.addExample",
            "widget.AddWordStudy.title",
            "widget.AddWordStudy.button.pass",
            "widget.AddWordStudy.button.addStudy",
            "widget.AddWordStudy.button.study",
            "widget.RememberWord.title",
            "widget.RememberWord.button.remember",
            "widget.RememberWord.button.showLater",
            "widget.RememberWord.button.startTraining",
            "widget.ChooseAnswerOption.title",
            "widget.SpellingInput.title",
            "widget.ListenWord.title",
            "widget.ListenWord.placeholder",
            "widget.MakingPairs.title",
            "widget.Result.title",
            "widget.Result.button.new",
            "widget.Result.button.goMain",
            "common.correct",
            "common.error",
            "common.check",
            "error.auth.failed",
            "error.avatar.empty",
            "error.avatar.invalid_type",
            "error.avatar.too_large",
            "error.avatar.save_failed",
            "error.email.invalid_format",
            "error.email.email_already_exists",
            "error.password.too_short",
            "error.password.missing_digit",
            "error.password.missing_uppercase",
            "error.password.missing_lowercase",
            "error.language.unsupported",
            "account.confirmDelete.title",
            "account.confirmDelete.description",
            "account.confirmDelete.delete",
            "account.confirmDelete.cancel",
            "widget.emptyStudy.title",
            "widget.emptyStudy.description",
            "widget.emptyStudy.button",
            "widget.emptyRepeat.title",
            "widget.emptyRepeat.description",
            "widget.emptyRepeat.button.study",
            "widget.emptyRepeat.button.home",
            "header.studyLanguage.title",
            "header.studyLanguage.description",
            "header.studyLanguage.wordsCount",
            "widget.MoreDetails.title",
            "widget.MoreDetails.description.beforeHighlight",
            "widget.MoreDetails.description.highlight",
            "widget.MoreDetails.description.afterHighlight",
            "widget.MoreDetails.howItWorks",
            "widget.MoreDetails.tooltip.first",
            "widget.MoreDetails.tooltip.next",
            "widget.MoreDetails.systemDescription",
            "widget.MoreDetails.trackProgress",
            "widget.MoreDetails.statusDescription",
            "widget.MoreDetails.status.check",
            "widget.MoreDetails.status.refresh",
            "widget.MoreDetails.status.dot",
            "widget.wordSets.title",
            "widget.wordSets.subtitle",
            "widget.wordSets.seeAll",
            "widget.wordSets.catalogTitle",
            "widget.wordSets.catalogSubtitle",
            "widget.wordSets.backToMain",
            "widget.wordSets.filterAll",
            "widget.wordSets.words",
            "widget.wordSets.addToDict",
            "widget.wordSets.added",
            "widget.wordSets.addedToDictBadge",
            "widget.wordSets.removeSet",
            "widget.wordSets.alreadyInDict",
            "widget.wordSets.addedInfo",
            "widget.wordSets.confirmDelete.title",
            "widget.wordSets.confirmDelete.description",
            "widget.wordSets.confirmDelete.cancel",
            "widget.wordSets.confirmDelete.delete",
            "widget.wordSets.filter.difficulty",
            "widget.wordSets.filter.category",
            "widget.wordSets.legend.beginner",
            "widget.wordSets.legend.intermediate",
            "widget.wordSets.legend.advanced",
            "widget.wordSets.emptyState",
            "widget.wordSets.previewEmpty",
            "widget.wordSets.loadMore",
            "widget.wordSets.loadMoreLoading",
            "catalog.category.general",
            "catalog.category.travel",
            "catalog.category.food",
            "catalog.category.business",
            "catalog.category.academic",
            "catalog.category.technology",
            "catalog.category.health",
            "catalog.category.sports",
            "leaderboard.title",
            "leaderboard.subtitle",
            "leaderboard.backToMain",
            "leaderboard.hero.yourLeague",
            "leaderboard.hero.progressText",
            "leaderboard.hero.progressMaxed",
            "leaderboard.hero.rank",
            "leaderboard.hero.weeklyXp",
            "leaderboard.countdown.label",
            "leaderboard.list.topOfWeek",
            "leaderboard.list.participants",
            "leaderboard.row.you",
            "leaderboard.row.xpUnit",
            "leaderboard.neighbors.label",
            "leaderboard.neighbors.jumpToMe",
            "leaderboard.leagues.title",
            "leaderboard.leagues.subtitle",
            "leaderboard.leagues.youAreHere",
            "leaderboard.leagues.xpRange",
            "leaderboard.leagues.xpRangeWithCurrent",
            "leaderboard.leagues.xpMin",
            "leaderboard.empty",
            "leaderboard.emptyNew",
            "widget.leaderboardPreview.yourLeague",
            "widget.leaderboardPreview.rankAndXp",
            "widget.leaderboardPreview.openLeaderboard",
            "widget.leagueUpModal.title",
            "widget.leagueUpModal.description",
            "widget.leagueUpModal.cta",
            "widget.leagueUpModal.later",
            "widget.resultEarnedXp.label",
            "widget.resultEarnedXp.perfectBonus",
            "widget.resultEarnedXp.openLeaderboard",
            "league.bronze",
            "league.silver",
            "league.gold",
            "league.platinum",
            "league.master",
            "league.legend"
    );

    /**
     * Возвращает все переводы интерфейса для указанного языка.
     *
     * @param selectLang код языка
     * @return карта ключей и локализованных значений
     */
    public ResponseEntity<?> getTranslation(String selectLang) {
        authValidationService.validateNativeLanguage(selectLang);

        Locale locale = Locale.forLanguageTag(selectLang);

        Map<String, String> translations = new HashMap<>();
        for (String key : TRANSLATION_KEYS) {
            try {
                String message = messageSource.getMessage(key, null, locale);
                translations.put(key, message);
            } catch (NoSuchMessageException e) {
                log.warn("Ключ перевода не найден: {}", key);
            }
        }

        log.info("Переводы загружены для языка: {}, количество ключей: {}", selectLang, translations.size());
        return ResponseEntity.ok(translations);
    }

}
