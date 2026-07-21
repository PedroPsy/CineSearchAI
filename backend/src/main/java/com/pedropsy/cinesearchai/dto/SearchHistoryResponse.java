package com.pedropsy.cinesearchai.dto;

import java.time.OffsetDateTime;

/**
 * Response for recent searches stored in PostgreSQL.
 */
public record SearchHistoryResponse(
        Long id,
        String query,
        String searchType,
        OffsetDateTime searchedAt
) {
}
