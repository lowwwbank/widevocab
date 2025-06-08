package com.betgroup.backend.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SuccessApiResponse {
    private boolean success;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String message;

    public SuccessApiResponse(boolean success) {
        this.success = success;
    }
}
