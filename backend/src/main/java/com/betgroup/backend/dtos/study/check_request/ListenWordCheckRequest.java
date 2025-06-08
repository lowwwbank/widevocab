package com.betgroup.backend.dtos.study.check_request;

import lombok.Data;

@Data
public class ListenWordCheckRequest {
    private String text;
    private String audioId;
}
