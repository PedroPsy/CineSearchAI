package com.pedropsy.cinesearchai.dto;

/**
 * Lightweight suggestion item shown while the user types a query.
 */
public record SearchSuggestionResponse(
        Long id,
        String title,
        String posterPath,
        Double voteAverage,
        String mediaType
) {
}
