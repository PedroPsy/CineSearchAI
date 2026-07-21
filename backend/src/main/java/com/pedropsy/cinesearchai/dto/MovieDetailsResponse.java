package com.pedropsy.cinesearchai.dto;

import java.util.List;

/**
 * Detailed movie payload for the movie details page.
 */
public record MovieDetailsResponse(
        Long id,
        String title,
        String originalTitle,
        String overview,
        String posterPath,
        String backdropPath,
        Double voteAverage,
        Integer voteCount,
        String releaseDate,
        Integer runtime,
        String originalLanguage,
        String status,
        String tagline,
        List<String> genres,
        List<String> productionCountries,
        List<String> spokenLanguages,
        CollectionResponse collection,
        List<MovieCastMemberResponse> cast,
        String director,
        List<MovieTrailerResponse> trailers,
        List<MovieSummaryResponse> similarMovies
) {
    public record CollectionResponse(Long id, String name, String posterPath, String backdropPath) {
    }
}
