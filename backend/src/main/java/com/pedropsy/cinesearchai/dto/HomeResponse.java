package com.pedropsy.cinesearchai.dto;

import java.util.List;

/**
 * Aggregated home screen payload containing the main movie carousels.
 */
public record HomeResponse(
        List<MovieSummaryResponse> trendingMovies,
        List<MovieSummaryResponse> popularMovies,
        List<MovieSummaryResponse> topRatedMovies,
        List<MovieSummaryResponse> upcomingMovies,
        List<MovieSummaryResponse> nowPlayingMovies
) {
}
