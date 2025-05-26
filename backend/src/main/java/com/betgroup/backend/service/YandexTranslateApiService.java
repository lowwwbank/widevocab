package com.betgroup.backend.service;

import com.betgroup.backend.dtos.yandex.YandexDetectLangRequest;
import com.betgroup.backend.dtos.yandex.YandexDetectLangResponse;
import com.betgroup.backend.dtos.yandex.YandexTranslateRequest;
import com.betgroup.backend.dtos.yandex.YandexTranslateResponse;
import com.betgroup.backend.entities.WordAudio;
import com.betgroup.backend.exception_handling.YandexApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class YandexTranslateApiService {
    private final RestTemplate restTemplate;
    private final LocaleService localeService;

    @Value("${yandex.translate.url}")
    private String translateUrl;
    @Value("${yandex.detect.lang.url}")
    private String detectLangUrl;
    @Value("${yandex.api.key}")
    private String apiKey;
    @Value("${yandex.folder.id}")
    private String folderId;

    public String translate(String word, String langFrom, String langTo) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Api-Key " + apiKey);

        YandexTranslateRequest request = new YandexTranslateRequest();
        request.setFolderId(folderId);
        request.setSourceLanguageCode(langFrom);
        request.setTargetLanguageCode(langTo);
        request.setTexts(List.of(word));

        HttpEntity<YandexTranslateRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<YandexTranslateResponse> response =
                restTemplate.exchange(translateUrl, HttpMethod.POST, entity, YandexTranslateResponse.class);

        return Optional.ofNullable(response.getBody())
                .flatMap(r -> r.getTranslations().stream().findFirst())
                .map(YandexTranslateResponse.Translation::getText)
                .orElseThrow(() -> new YandexApiException(YandexApiException.ErrorCode.TRANSLATION_FAILED));
    }

    public String detectLanguage(String text) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Api-Key " + apiKey);

        YandexDetectLangRequest request = new YandexDetectLangRequest();
        request.setFolderId(folderId);
        request.setText(text);

        HttpEntity<YandexDetectLangRequest> entity = new HttpEntity<>(request, headers);

        ResponseEntity<YandexDetectLangResponse> response =
                restTemplate.exchange(detectLangUrl, HttpMethod.POST, entity, YandexDetectLangResponse.class);

        return Optional.ofNullable(response.getBody())
                .map(YandexDetectLangResponse::getLanguageCode)
                .orElseThrow(() -> new YandexApiException(YandexApiException.ErrorCode.LANG_DETECTION_FAILED));

    }

    public WordAudio synthesizeWord(String word) {
        return new WordAudio();
    }

}
