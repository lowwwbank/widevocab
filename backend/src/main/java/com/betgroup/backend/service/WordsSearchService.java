package com.betgroup.backend.service;

import com.betgroup.backend.dtos.WordsSearchResponse;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordsSearchService {


    public ResponseEntity<WordsSearchResponse> getWordsSearch(CustomUserDetails userDetails, String query) {
      return null;
    }

}
