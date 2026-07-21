package com.pedropsy.cinesearchai.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pedropsy.cinesearchai.cache.MovieCacheService;
import com.pedropsy.cinesearchai.dto.MovieCastMemberResponse;
import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.dto.MovieTrailerResponse;
import com.pedropsy.cinesearchai.dto.PageResponse;
import com.pedropsy.cinesearchai.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * TMDb client implementation responsible for HTTP access and Redis caching.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class TmdbMovieApiClient implements MovieApiClient {

    private static final Duration DEFAULT_TTL = Duration.ofHours(6);

    private final WebClient tmdbWebClient;
    private final MovieCacheService cacheService;
    private final ObjectMapper objectMapper;

    @Value("${cinesearch.tmdb.api-key:}")
    private String apiKey;

    @Override
    public PageResponse<MovieSummaryResponse> searchMovies(String query, int page) {
        return fetchSummaries("search:movie:" + query + ':' + page, uriBuilder -> uriBuilder
                .path("/search/movie")
                .queryParam("query", query)
                .queryParam("page", page)
                .queryParam("include_adult", false)
                .build());
    }

    @Override
    public PageResponse<MovieSummaryResponse> getTrendingMovies(String timeWindow, int page) {
        return fetchSummaries("trending:" + timeWindow + ':' + page, uriBuilder -> uriBuilder
                .path("/trending/movie/{timeWindow}")
                .queryParam("page", page)
                .build(timeWindow));
    }

    @Override
    public PageResponse<MovieSummaryResponse> getPopularMovies(int page) {
        return fetchSummaries("popular:" + page, uriBuilder -> uriBuilder
                .path("/movie/popular")
                .queryParam("page", page)
                .build());
    }

    @Override
    public PageResponse<MovieSummaryResponse> getTopRatedMovies(int page) {
        return fetchSummaries("top-rated:" + page, uriBuilder -> uriBuilder
                .path("/movie/top_rated")
                .queryParam("page", page)
                .build());
    }

    @Override
    public PageResponse<MovieSummaryResponse> getUpcomingMovies(int page) {
        return fetchSummaries("upcoming:" + page, uriBuilder -> uriBuilder
                .path("/movie/upcoming")
                .queryParam("page", page)
                .build());
    }

    @Override
    public PageResponse<MovieSummaryResponse> getNowPlayingMovies(int page) {
        return fetchSummaries("now-playing:" + page, uriBuilder -> uriBuilder
                .path("/movie/now_playing")
                .queryParam("page", page)
                .build());
    }

    @Override
    public MovieDetailsResponse getMovieDetails(Long movieId) {
        String cacheKey = "movie:details:" + movieId;
        JsonNode root = fetchJson(cacheKey, uriBuilder -> uriBuilder
                .path("/movie/{movieId}")
                .queryParam("append_to_response", "credits,videos,similar")
                .build(movieId));
        return toMovieDetails(root);
    }

    private PageResponse<MovieSummaryResponse> fetchSummaries(String cacheKey, Function<UriBuilder, ?> uriFunction) {
        JsonNode root = fetchJson(cacheKey, uriFunction);
        JsonNode results = root.path("results");
        List<MovieSummaryResponse> movies = new ArrayList<>();
        for (JsonNode item : results) {
            movies.add(toMovieSummary(item));
        }
        return new PageResponse<>(movies, root.path("page").asInt(1), root.path("total_pages").asInt(1), root.path("total_results").asInt(movies.size()));
    }

    private JsonNode fetchJson(String cacheKey, Function<UriBuilder, ?> uriFunction) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ExternalServiceException("TMDb API key is not configured");
        }

        Optional<String> cached = cacheService.get(cacheKey, String.class);
        if (cached.isPresent()) {
            log.info("event=tmdb_cache_hit key={}", cacheKey);
            return readTree(cached.get());
        }

        log.info("event=tmdb_cache_miss key={}", cacheKey);
        log.info("event=tmdb_request_started operation=fetch_movies");

        String payload = tmdbWebClient.get()
                .uri(uriBuilder -> {
                    uriBuilder.queryParam("api_key", apiKey);
                    uriFunction.apply(uriBuilder);
                    return uriBuilder.build();
                })
                .retrieve()
                .bodyToMono(String.class)
                .block();

        if (payload == null) {
            throw new ExternalServiceException("TMDb returned an empty response");
        }

        cacheService.put(cacheKey, payload, DEFAULT_TTL);
        log.info("event=tmdb_response_cached key={}", cacheKey);
        return readTree(payload);
    }

    private MovieSummaryResponse toMovieSummary(JsonNode node) {
        List<String> genres = new ArrayList<>();
        JsonNode genresNode = node.path("genre_ids");
        if (genresNode.isArray()) {
            for (JsonNode genre : genresNode) {
                genres.add(String.valueOf(genre.asLong()));
            }
        }

        return new MovieSummaryResponse(
                node.path("id").asLong(),
                node.path("title").asText(node.path("name").asText("")),
                node.path("original_title").asText(""),
                node.path("overview").asText(""),
                node.path("poster_path").asText(null),
                node.path("backdrop_path").asText(null),
                node.path("vote_average").asDouble(0),
                node.path("vote_count").asInt(0),
                node.path("release_date").asText(null),
                genres,
                node.path("adult").asBoolean(false),
                node.path("original_language").asText(null),
                node.path("popularity").asDouble(0)
        );
    }

    private MovieDetailsResponse toMovieDetails(JsonNode node) {
        List<String> genres = readStringList(node.path("genres"), "name");
        List<String> countries = readStringList(node.path("production_countries"), "name");
        List<String> languages = readStringList(node.path("spoken_languages"), "english_name");
        List<MovieCastMemberResponse> cast = readCast(node.path("credits").path("cast"));
        List<MovieTrailerResponse> trailers = readTrailers(node.path("videos").path("results"));
        List<MovieSummaryResponse> similarMovies = readSimilar(node.path("similar").path("results"));
        MovieDetailsResponse.CollectionResponse collection = null;
        JsonNode collectionNode = node.path("belongs_to_collection");
        if (!collectionNode.isMissingNode() && !collectionNode.isNull()) {
            collection = new MovieDetailsResponse.CollectionResponse(
                    collectionNode.path("id").asLong(),
                    collectionNode.path("name").asText(null),
                    collectionNode.path("poster_path").asText(null),
                    collectionNode.path("backdrop_path").asText(null)
            );
        }

        return new MovieDetailsResponse(
                node.path("id").asLong(),
                node.path("title").asText(node.path("name").asText("")),
                node.path("original_title").asText(""),
                node.path("overview").asText(""),
                node.path("poster_path").asText(null),
                node.path("backdrop_path").asText(null),
                node.path("vote_average").asDouble(0),
                node.path("vote_count").asInt(0),
                node.path("release_date").asText(null),
                node.path("runtime").asInt(0),
                node.path("original_language").asText(null),
                node.path("status").asText(null),
                node.path("tagline").asText(null),
                genres,
                countries,
                languages,
                collection,
                cast,
                findDirector(node.path("credits").path("crew")),
                trailers,
                similarMovies
        );
    }

    private List<String> readStringList(JsonNode node, String property) {
        List<String> values = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode item : node) {
                values.add(item.path(property).asText(null));
            }
        }
        values.removeIf(Objects::isNull);
        return values;
    }

    private List<MovieCastMemberResponse> readCast(JsonNode node) {
        List<MovieCastMemberResponse> cast = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode item : node) {
                cast.add(new MovieCastMemberResponse(
                        item.path("id").asLong(),
                        item.path("name").asText(null),
                        item.path("character").asText(null),
                        item.path("profile_path").asText(null)
                ));
            }
        }
        return cast;
    }

    private List<MovieTrailerResponse> readTrailers(JsonNode node) {
        List<MovieTrailerResponse> trailers = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode item : node) {
                trailers.add(new MovieTrailerResponse(
                        item.path("id").asText(null),
                        item.path("key").asText(null),
                        item.path("name").asText(null),
                        item.path("site").asText(null),
                        item.path("type").asText(null),
                        item.path("official").asBoolean(false)
                ));
            }
        }
        return trailers;
    }

    private List<MovieSummaryResponse> readSimilar(JsonNode node) {
        List<MovieSummaryResponse> movies = new ArrayList<>();
        if (node.isArray()) {
            for (JsonNode item : node) {
                movies.add(toMovieSummary(item));
            }
        }
        return movies;
    }

    private String findDirector(JsonNode node) {
        if (node.isArray()) {
            for (JsonNode item : node) {
                if ("Director".equalsIgnoreCase(item.path("job").asText())) {
                    return item.path("name").asText(null);
                }
            }
        }
        return null;
    }

    private JsonNode readTree(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (Exception exception) {
            throw new ExternalServiceException("Unable to parse TMDb response", exception);
        }
    }
}
