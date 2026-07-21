package com.pedropsy.cinesearchai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pedropsy.cinesearchai.cache.MovieCacheService;
import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.exception.ExternalServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SuppressWarnings("null")
class TmdbMovieApiClientTest {

  private final WebClient webClient = WebClient.builder().baseUrl("http://localhost").build();
  private final MovieCacheService cacheService = new NoopMovieCacheService();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private TmdbMovieApiClient client;

    @BeforeEach
    void setUp() {
        client = new TmdbMovieApiClient(webClient, cacheService, objectMapper);
    }

    @Test
    void searchMoviesFailsFastWhenApiKeyIsMissing() {
        assertThatThrownBy(() -> client.searchMovies("matrix", 1))
                .isInstanceOf(ExternalServiceException.class)
                .hasMessage("TMDb API key is not configured");
    }

    @Test
    void toMovieSummaryMapsFallbackAndGenreFields() throws Exception {
      ReflectionTestUtils.setField((Object) client, "apiKey", "test-key");
        JsonNode node = objectMapper.readTree("""
                {
                  "id": 10,
                  "name": "The Name",
                  "original_title": "Original Title",
                  "overview": "Overview",
                  "poster_path": "/poster.jpg",
                  "backdrop_path": "/backdrop.jpg",
                  "vote_average": 7.5,
                  "vote_count": 300,
                  "release_date": "2024-01-01",
                  "genre_ids": [28, 12],
                  "adult": true,
                  "original_language": "en",
                  "popularity": 123.4
                }
                """);

              MovieSummaryResponse response = ReflectionTestUtils.invokeMethod((Object) client, "toMovieSummary", node);
              assertNotNull(response);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.title()).isEqualTo("The Name");
        assertThat(response.originalTitle()).isEqualTo("Original Title");
        assertThat(response.genres()).containsExactly("28", "12");
        assertThat(response.adult()).isTrue();
    }

    @Test
    void toMovieDetailsMapsNestedCollectionsCastTrailersAndDirector() throws Exception {
      ReflectionTestUtils.setField((Object) client, "apiKey", "test-key");
        JsonNode node = objectMapper.readTree("""
                {
                  "id": 42,
                  "title": "The Answer",
                  "original_title": "The Original Answer",
                  "overview": "A deep thought",
                  "poster_path": "/poster.jpg",
                  "backdrop_path": "/backdrop.jpg",
                  "vote_average": 8.8,
                  "vote_count": 4242,
                  "release_date": "1979-10-01",
                  "runtime": 120,
                  "original_language": "en",
                  "status": "Released",
                  "tagline": "Don't panic",
                  "genres": [
                    {"name": "Adventure"},
                    {"name": null}
                  ],
                  "production_countries": [
                    {"name": "United States"}
                  ],
                  "spoken_languages": [
                    {"english_name": "English"}
                  ],
                  "belongs_to_collection": {
                    "id": 900,
                    "name": "Trilogy",
                    "poster_path": "/collection-poster.jpg",
                    "backdrop_path": "/collection-backdrop.jpg"
                  },
                  "credits": {
                    "cast": [
                      {
                        "id": 1,
                        "name": "Actor One",
                        "character": "Lead",
                        "profile_path": "/actor-one.jpg"
                      }
                    ],
                    "crew": [
                      {
                        "job": "Producer",
                        "name": "Producer Name"
                      },
                      {
                        "job": "Director",
                        "name": "Director Name"
                      }
                    ]
                  },
                  "videos": {
                    "results": [
                      {
                        "id": "trailer-1",
                        "key": "abc123",
                        "name": "Official Trailer",
                        "site": "YouTube",
                        "type": "Trailer",
                        "official": true
                      }
                    ]
                  },
                  "similar": {
                    "results": [
                      {
                        "id": 43,
                        "title": "Similar One",
                        "genre_ids": [16]
                      }
                    ]
                  }
                }
                """);

              MovieDetailsResponse response = ReflectionTestUtils.invokeMethod((Object) client, "toMovieDetails", node);
              assertNotNull(response);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.title()).isEqualTo("The Answer");
        assertThat(response.genres()).containsExactly("Adventure");
        assertThat(response.productionCountries()).containsExactly("United States");
        assertThat(response.spokenLanguages()).containsExactly("English");
        assertThat(response.collection()).isNotNull();
        assertThat(response.collection().name()).isEqualTo("Trilogy");
        assertThat(response.cast()).hasSize(1);
        assertThat(response.cast().get(0).name()).isEqualTo("Actor One");
        assertThat(response.director()).isEqualTo("Director Name");
        assertThat(response.trailers()).hasSize(1);
        assertThat(response.similarMovies()).hasSize(1);
        assertThat(response.similarMovies().get(0).title()).isEqualTo("Similar One");
    }

    private static final class NoopMovieCacheService implements MovieCacheService {

      @Override
      public <T> java.util.Optional<T> get(String key, Class<T> type) {
        return java.util.Optional.empty();
      }

      @Override
      public void put(String key, Object value, java.time.Duration ttl) {
      }
    }
}