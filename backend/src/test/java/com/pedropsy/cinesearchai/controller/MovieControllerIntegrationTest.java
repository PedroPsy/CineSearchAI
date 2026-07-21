package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.PageResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.integration.PostgresRedisIntegrationTestSupport;
import com.pedropsy.cinesearchai.service.MovieService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovieControllerIntegrationTest extends PostgresRedisIntegrationTestSupport {

    @Autowired private MockMvc mockMvc;
    @MockBean private MovieService movieService;

    @Test
    void popularMoviesEndpointRemainsPublic() throws Exception {
        MovieSummaryResponse movie = new MovieSummaryResponse(1L, "Dune", "Dune", "", null, null,
                8.0, 10, "2021-10-22", List.of(), false, "en", 1.0);
        when(movieService.getPopular(1)).thenReturn(new PageResponse<>(List.of(movie), 1, 1, 1));

        mockMvc.perform(get("/movies/popular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].title").value("Dune"));
    }
}
