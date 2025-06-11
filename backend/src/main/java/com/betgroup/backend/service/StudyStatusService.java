package com.betgroup.backend.service;

import com.betgroup.backend.dtos.StudyStatus;
import com.betgroup.backend.entities.UserDictionary;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class StudyStatusService {
    private final UserService userService;

    public ResponseEntity<StudyStatus> getStudyStatus(CustomUserDetails userDetails) {
        UserDictionary userDictionary = userService.findById(userDetails.getUserId()).getUserDictionary();

        StudyStatus studyStatus = new StudyStatus(
                userDictionary.getDailyWordGoal(),
                userDictionary.getLearnedWordsToday(),
                userDictionary.getTotalLearned(),
                userDictionary.getAveragePacePerDay(),
                userDictionary.getTotalInDictionary()
        );

        return ResponseEntity.ok(studyStatus);
    }
}
