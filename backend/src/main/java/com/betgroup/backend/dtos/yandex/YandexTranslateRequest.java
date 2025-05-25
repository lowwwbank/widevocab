package com.betgroup.backend.dtos.yandex;

import lombok.Data;
import java.util.List;

@Data
public class YandexTranslateRequest {
    private String folderId;
    private String sourceLanguageCode;
    private String targetLanguageCode;
    private List<String> texts;
}

