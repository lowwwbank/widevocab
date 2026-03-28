package com.betgroup.backend.service;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UserDictionaryNotFoundException;
import com.betgroup.backend.repository.UserDictionaryRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserDictionaryStatsService {
    private final UserDictionaryRepository userDictionaryRepository;

    public UserDictionary findById(long id) {
        return userDictionaryRepository.findById(id).orElseThrow(UserDictionaryNotFoundException::new);
    }

    public ResponseEntity<StudyStatus> getStudyStatus(CustomUserDetails userDetails) {
        UserDictionary userDictionary = findById(userDetails.getUserId());

        StudyStatus studyStatus = new StudyStatus(
                userDictionary.getDailyWordGoal(),
                userDictionary.getLearnedWordsToday(),
                userDictionary.getTotalLearned(),
                (int)userDictionary.getAveragePacePerDay(),
                userDictionary.getTotalInDictionary()
        );

        return ResponseEntity.ok(studyStatus);
    }

    @Transactional
    public void addNewWord(Long userId){
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalInDictionary = userDictionary.getTotalInDictionary();

        userDictionary.setTotalInDictionary(totalInDictionary + 1);
        userDictionaryRepository.save(userDictionary);
    }

    @Transactional
    public void learnWord(Long userId) {
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalLearned = userDictionary.getTotalLearned();
        int learnedWordsToday = userDictionary.getLearnedWordsToday();
        double averagePacePerDay = userDictionary.getAveragePacePerDay();

        if (learnedWordsToday == 0){
            userDictionary.setLearningDays(userDictionary.getLearningDays() + 1);
        }

        userDictionary.setTotalLearned(totalLearned + 1);
        userDictionary.setLearnedWordsToday(learnedWordsToday + 1);
        userDictionary.setAveragePacePerDay((averagePacePerDay * userDictionary.getLearningDays() + 1) / userDictionary.getLearningDays());

        userDictionaryRepository.save(userDictionary);
    }

    @Transactional
    public void removeWord(Long userId, WordStatus wordStatus) {
        UserDictionary userDictionary = userDictionaryRepository.findById(userId).orElseThrow(UserDictionaryNotFoundException::new);

        int totalLearned = userDictionary.getTotalLearned();
        int totalInDictionary = userDictionary.getTotalInDictionary();

        userDictionary.setTotalInDictionary(Math.max(0, totalInDictionary - 1));

        if (wordStatus != WordStatus.NEW) {
            userDictionary.setTotalLearned(Math.max(0, totalLearned - 1));
        }

        userDictionaryRepository.save(userDictionary);
    }
}
