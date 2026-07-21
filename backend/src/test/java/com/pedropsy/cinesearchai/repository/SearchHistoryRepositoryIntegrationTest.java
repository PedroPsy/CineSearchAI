package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.integration.PostgresRedisIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SearchHistoryRepositoryIntegrationTest extends PostgresRedisIntegrationTestSupport {

    @Autowired private UserRepository userRepository;
    @Autowired private SearchHistoryRepository searchHistoryRepository;

    @Test
    void returnsAndDeletesHistoryForTheSpecifiedOwner() {
        UserEntity owner = userRepository.save(UserEntity.builder().name("Owner").email("owner@example.com").password("hash").build());
        UserEntity otherUser = userRepository.save(UserEntity.builder().name("Other").email("other@example.com").password("hash").build());
        SearchHistoryEntity entry = searchHistoryRepository.save(SearchHistoryEntity.builder()
                .user(owner).query("matrix").searchType("SEARCH").build());

        assertThat(searchHistoryRepository.findTop20ByUserOrderBySearchedAtDesc(owner)).extracting(SearchHistoryEntity::getQuery)
                .containsExactly("matrix");
        assertThat(searchHistoryRepository.findByUserAndId(otherUser, entry.getId())).isEmpty();
        searchHistoryRepository.deleteByUserAndId(owner, entry.getId());
        assertThat(searchHistoryRepository.findById(entry.getId())).isEmpty();
    }
}
