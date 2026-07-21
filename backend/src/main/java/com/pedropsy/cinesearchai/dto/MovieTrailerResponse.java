package com.pedropsy.cinesearchai.dto;

/**
 * Trailer data rendered in the trailer modal.
 */
public record MovieTrailerResponse(
        String id,
        String key,
        String name,
        String site,
        String type,
        Boolean official
) {
}
