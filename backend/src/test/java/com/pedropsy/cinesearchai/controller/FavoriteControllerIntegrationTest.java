package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.integration.PostgresRedisIntegrationTestSupport;
import com.pedropsy.cinesearchai.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FavoriteControllerIntegrationTest extends PostgresRedisIntegrationTestSupport {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;

    @BeforeEach
    void createUser() {
        if (userRepository.findByEmailIgnoreCase("favorite@example.com").isEmpty()) {
            userRepository.save(UserEntity.builder().name("Favorite").email("favorite@example.com").password("hash").build());
        }
    }

    @Test
    void authenticatedUserCanCreateAndListOwnFavorite() throws Exception {
        var authenticatedUser = SecurityMockMvcRequestPostProcessors.user("favorite@example.com").roles("USER");

        mockMvc.perform(post("/favorites").with(authenticatedUser)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"movieId\":42,\"title\":\"The Answer\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.movieId").value(42));

        mockMvc.perform(get("/favorites").with(authenticatedUser))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].movieId").value(42));
    }
}
