package com.betgroup.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SuccessApiResponse {
    private boolean ok;
    private String errorMessage;

    public SuccessApiResponse(String errorMessage) {
        this.ok = false;
        this.errorMessage = errorMessage;
    }

    public SuccessApiResponse() {
        this.ok = true;
    }
}
