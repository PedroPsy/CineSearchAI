package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.dto.SearchHistoryResponse;
import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import com.pedropsy.cinesearchai.repository.SearchHistoryRepository;
import com.pedropsy.cinesearchai.service.HistoryService;
import com.pedropsy.cinesearchai.service.UserService;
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
    private final UserService userService;

    @Override
    public List<SearchHistoryResponse> listRecentSearches() {
        return searchHistoryRepository.findTop20ByUserOrderBySearchedAtDesc(userService.getAuthenticatedUser()).stream()
                .map(entry -> new SearchHistoryResponse(entry.getId(), entry.getQuery(), entry.getSearchType(), entry.getSearchedAt()))
                .toList();
    }

    @Override
    @Transactional
    public void deleteHistory(Long historyId) {
        SearchHistoryEntity history = searchHistoryRepository.findByUserAndId(userService.getAuthenticatedUser(), historyId)
                .orElseThrow(() -> new IllegalArgumentException("History entry not found"));
        searchHistoryRepository.delete(history);
    }
}
