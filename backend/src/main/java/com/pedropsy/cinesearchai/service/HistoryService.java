package com.pedropsy.cinesearchai.service;

import com.pedropsy.cinesearchai.dto.SearchHistoryResponse;

import java.util.List;

/**
 * Exposes recent search lookups stored in PostgreSQL.
 */
public interface HistoryService {

    List<SearchHistoryResponse> listRecentSearches();

    void deleteHistory(Long historyId);
}
