package com.betgroup.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OkApiResponse {
    private boolean ok;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String errorMessage;

    public OkApiResponse(String errorMessage) {
        this.ok = false;
        this.errorMessage = errorMessage;
    }

    public OkApiResponse() {
        this.ok = true;
    }
}
