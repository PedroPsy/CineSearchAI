package com.pedropsy.cinesearchai.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request to add or remove a favorite movie.
 */
public record FavoriteRequest(
        @NotNull Long movieId,
        String title,
        String posterPath,
        Double voteAverage,
        String releaseDate
) {
}
