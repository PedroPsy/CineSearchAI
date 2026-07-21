package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import com.pedropsy.cinesearchai.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for search history entries.
 */
public interface SearchHistoryRepository extends JpaRepository<SearchHistoryEntity, Long> {

    List<SearchHistoryEntity> findTop20ByOrderBySearchedAtDesc();

    List<SearchHistoryEntity> findTop20ByUserOrderBySearchedAtDesc(UserEntity user);

    Optional<SearchHistoryEntity> findByUserAndId(UserEntity user, Long id);

    void deleteByUserAndId(UserEntity user, Long id);
}
