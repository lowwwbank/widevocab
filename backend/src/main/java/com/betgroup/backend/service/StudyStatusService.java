package com.betgroup.backend.service;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.UserDictionary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Principal;

@Service
@RequiredArgsConstructor
public class StudyStatusService {
    private final UserService userService;

    public StudyStatus getStudyStatus(Principal principal) {
        UserDictionary userDictionary = userService.findUserByEmail(principal.getName()).getUserDictionary();

        return new StudyStatus(
                userDictionary.getDailyWordGoal(),
                userDictionary.getLearnedWordsToday(),
                userDictionary.getTotalLearned(),
                userDictionary.getAveragePacePerDay(),
                userDictionary.getTotalInDictionary()
        );
    }
}
