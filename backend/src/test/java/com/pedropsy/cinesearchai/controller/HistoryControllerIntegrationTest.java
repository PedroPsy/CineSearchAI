package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.integration.PostgresRedisIntegrationTestSupport;
import com.pedropsy.cinesearchai.repository.SearchHistoryRepository;
import com.pedropsy.cinesearchai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class HistoryControllerIntegrationTest extends PostgresRedisIntegrationTestSupport {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private SearchHistoryRepository searchHistoryRepository;
    private Long historyId;

    @BeforeEach
    void prepareHistory() {
        UserEntity user = userRepository.findByEmailIgnoreCase("history@example.com")
                .orElseGet(() -> userRepository.save(UserEntity.builder().name("History").email("history@example.com").password("hash").build()));
        historyId = searchHistoryRepository.save(SearchHistoryEntity.builder()
                .user(user).query("dune").searchType("SEARCH").build()).getId();
    }

    @Test
    void authenticatedUserCanListAndDeleteOwnHistory() throws Exception {
        var authenticatedUser = SecurityMockMvcRequestPostProcessors.user("history@example.com").roles("USER");

        mockMvc.perform(get("/history").with(authenticatedUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].query").value("dune"));
        mockMvc.perform(delete("/history/{historyId}", historyId).with(authenticatedUser))
                .andExpect(status().isNoContent());
    }
}
