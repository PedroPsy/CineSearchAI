package com.pedropsy.cinesearchai.dto;

/**
 * Filter payload for the advanced movie listing and future query interpretation.
 */
public record MovieFilterRequest(
        Integer year,
        String genre,
        Double minRating,
        String language,
        String sortBy,
        Integer page
) {
}
