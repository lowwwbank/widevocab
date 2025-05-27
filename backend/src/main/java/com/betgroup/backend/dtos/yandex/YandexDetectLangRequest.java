package com.betgroup.backend.dtos.yandex;

import lombok.Data;
import java.util.List;

@Data
public class YandexDetectLangRequest {
    private String folderId;
    private String text;
    private List<String> languageCodeHints;
}