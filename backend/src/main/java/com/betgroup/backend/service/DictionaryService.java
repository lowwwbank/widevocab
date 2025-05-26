package com.betgroup.backend.service;

import com.betgroup.backend.dtos.DictionaryListResponse;
import com.betgroup.backend.entities.Word;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.entities.WordExample;
import com.betgroup.backend.entities.WordStatus;
import com.betgroup.backend.repository.WordRepository;
import com.betgroup.backend.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DictionaryService {
    private final WordRepository wordRepository;
    private final WordAudioService wordAudioService;


    public ResponseEntity<DictionaryListResponse> getDictionary(int offset, int limit, String sortBy, CustomUserDetails userDetails) {
        Sort sort = getSort(sortBy);
        Pageable pageable = PageRequest.of(offset / limit, limit, sort);

        Page<Word> page;

        // Если фильтрация по статусу (например, learned), обрабатываем отдельно:
        if (sortBy.equals("learned")) {
            page = wordRepository.findAllByUserIdAndStatus(
                    userDetails.getUserId(), WordStatus.LEARNED, pageable);
        }else if (sortBy.equals("repeat")) {
            page = wordRepository.findAllByUserIdAndStatus(
                    userDetails.getUserId(), WordStatus.LEARNING, pageable);
        }else {
            page = wordRepository.findAllByUserId(userDetails.getUserId(), pageable);
        }

        List<DictionaryListResponse.DictionaryEntry> words = page.getContent().stream().map(word -> {
            DictionaryListResponse.DictionaryEntry dto = new DictionaryListResponse.DictionaryEntry();
            dto.setLangFrom(word.getUserLangWord());
            dto.setLangTo(word.getStudyLangWord());
            dto.setStatus(word.getStatus().name().toLowerCase());
            dto.setAudioId(word.getWordAudio().getId());
            dto.setExamples(
                    word.getExamples().stream()
                            .map(WordExample::getSentence)
                            .collect(Collectors.toList())
            );
            return dto;
        }).collect(Collectors.toList());

        DictionaryListResponse response = new DictionaryListResponse();
        response.setTotal(page.getTotalElements());
        response.setDictionary(words);

        return ResponseEntity.ok(response);
    }

    private Sort getSort(String sortBy) {
        return switch (sortBy) {
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "az"     -> Sort.by(Sort.Direction.ASC, "studyLangWord");
            case "za"     -> Sort.by(Sort.Direction.DESC, "studyLangWord");
            default       -> Sort.by(Sort.Direction.DESC, "createdAt"); // fallback
        };
    }

    public ResponseEntity<WordAudio> getAudio(String word) {
        WordAudio wordAudio = wordAudioService.getAudio(word);
        return ResponseEntity.ok(wordAudio);
    }

}
