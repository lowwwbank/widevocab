package com.betgroup.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DictionaryListResponse {
    private long total;
    private List<DictionaryEntry> dictionary;

    @Data
    public static class DictionaryEntry {
        private String langFrom;
        private String langTo;
        private String status; // будет new/learned/learning
        private Long audioId;
        private List<String> examples;
    }
}

