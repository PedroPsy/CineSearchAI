package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * JPA repository for search history entries.
 */
public interface SearchHistoryRepository extends JpaRepository<SearchHistoryEntity, Long> {

    List<SearchHistoryEntity> findTop20ByOrderBySearchedAtDesc();
}
