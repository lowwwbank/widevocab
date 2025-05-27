package com.betgroup.backend.service;

import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.exception_handling.UserDictionaryNotFoundException;
import com.betgroup.backend.repository.UserDictionaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserDictionaryStatsService {

    private final UserDictionaryRepository userDictionaryRepository;

    @Transactional
    public void updateStatsOnStatusChange(Long userId, WordStatus oldStatus, WordStatus newStatus) {
        if (oldStatus == newStatus) return;

        UserDictionary userDict = userDictionaryRepository.findById(userId)
                .orElseThrow(UserDictionaryNotFoundException::new);

        boolean wasLearned = oldStatus == WordStatus.LEARNED;
        boolean isLearned = newStatus == WordStatus.LEARNED;

        if (!wasLearned && isLearned) {
            userDict.setTotalLearned(userDict.getTotalLearned() + 1);
            userDict.setLearnedWordsToday(userDict.getLearnedWordsToday() + 1);
        } else if (wasLearned && !isLearned) {
            userDict.setTotalLearned(userDict.getTotalLearned() - 1);
            userDict.setLearnedWordsToday(Math.max(0, userDict.getLearnedWordsToday() - 1));
        }

        userDictionaryRepository.save(userDict);
    }

    public void incrementTotalInDictionary(Long userId) {
        UserDictionary userDict = userDictionaryRepository.findById(userId)
                .orElseThrow(UserDictionaryNotFoundException::new);
        userDict.setTotalInDictionary(userDict.getTotalInDictionary() + 1);
        userDictionaryRepository.save(userDict);
    }

    public void decrementTotalInDictionary(Long userId) {
        UserDictionary userDict = userDictionaryRepository.findById(userId)
                .orElseThrow(UserDictionaryNotFoundException::new);
        userDict.setTotalInDictionary(Math.max(0, userDict.getTotalInDictionary() - 1));
        userDictionaryRepository.save(userDict);
    }
}
