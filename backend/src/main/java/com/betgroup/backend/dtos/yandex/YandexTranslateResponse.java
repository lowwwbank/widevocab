package com.betgroup.backend.dtos.yandex;

import lombok.Data;
import java.util.List;

@Data
public class YandexTranslateResponse {
    private List<Translation> translations;

    @Data
    public static class Translation {
        private String text;
    }
}

