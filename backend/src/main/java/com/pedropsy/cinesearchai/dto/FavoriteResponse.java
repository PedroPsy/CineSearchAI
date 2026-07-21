package com.pedropsy.cinesearchai.dto;

import java.time.OffsetDateTime;

/**
 * Response returned when a movie is stored or fetched as a favorite.
 */
public record FavoriteResponse(
        Long id,
        Long movieId,
        String title,
        String posterPath,
        Double voteAverage,
        String releaseDate,
        OffsetDateTime createdAt
) {
}
