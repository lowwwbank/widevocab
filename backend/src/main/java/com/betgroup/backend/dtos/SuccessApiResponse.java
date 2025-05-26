package com.betgroup.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SuccessApiResponse {
    private boolean ok;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorMessage;

    public SuccessApiResponse(String errorMessage) {
        this.ok = false;
        this.errorMessage = errorMessage;
    }

    public SuccessApiResponse() {
        this.ok = true;
    }
}
