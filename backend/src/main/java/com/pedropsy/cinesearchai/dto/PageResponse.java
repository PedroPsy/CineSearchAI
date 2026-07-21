package com.pedropsy.cinesearchai.dto;

import java.util.List;

/**
 * Generic page wrapper for TMDb and application responses.
 */
public record PageResponse<T>(
        List<T> items,
        int page,
        int totalPages,
        int totalResults
) {
}
