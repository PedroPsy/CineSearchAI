package com.pedropsy.cinesearchai.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Search request payload with pagination and filter inputs.
 */
public record SearchRequest(
        @NotBlank String query,
        @Min(1) int page,
        Integer year,
        String genre,
        String language,
        Double minRating,
        String sortBy
) {
    public SearchRequest {
        if (page < 1) {
            page = 1;
        }
    }
}
