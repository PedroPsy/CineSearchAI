package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.dto.SearchHistoryResponse;
import com.pedropsy.cinesearchai.repository.SearchHistoryRepository;
import com.pedropsy.cinesearchai.service.HistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Returns the most recent searches stored in the database.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HistoryServiceImpl implements HistoryService {

    private final SearchHistoryRepository searchHistoryRepository;

    @Override
    public List<SearchHistoryResponse> listRecentSearches() {
        return searchHistoryRepository.findTop20ByOrderBySearchedAtDesc().stream()
                .map(entry -> new SearchHistoryResponse(entry.getId(), entry.getQuery(), entry.getSearchType(), entry.getSearchedAt()))
                .toList();
    }
}
