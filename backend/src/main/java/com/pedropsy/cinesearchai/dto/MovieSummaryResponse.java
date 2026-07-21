package com.pedropsy.cinesearchai.dto;

import java.util.List;

/**
 * Lightweight movie representation used in carousels, search results, and grids.
 */
public record MovieSummaryResponse(
        Long id,
        String title,
        String originalTitle,
        String overview,
        String posterPath,
        String backdropPath,
        Double voteAverage,
        Integer voteCount,
        String releaseDate,
        List<String> genres,
        Boolean adult,
        String originalLanguage,
        Double popularity
) {
}
