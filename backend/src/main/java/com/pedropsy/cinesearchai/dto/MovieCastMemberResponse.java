package com.pedropsy.cinesearchai.dto;

/**
 * Cast member payload shown on the movie details page.
 */
public record MovieCastMemberResponse(
        Long id,
        String name,
        String character,
        String profilePath
) {
}
