package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.client.MovieApiClient;
import com.pedropsy.cinesearchai.dto.HomeResponse;
import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.dto.PageResponse;
import com.pedropsy.cinesearchai.dto.SearchSuggestionResponse;
import com.pedropsy.cinesearchai.entity.SearchHistoryEntity;
import com.pedropsy.cinesearchai.repository.SearchHistoryRepository;
import com.pedropsy.cinesearchai.service.MovieService;
import com.pedropsy.cinesearchai.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Default movie service implementation orchestrating TMDb access and search history persistence.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieApiClient movieApiClient;
    private final SearchHistoryRepository searchHistoryRepository;
    private final UserService userService;

    @Override
    public HomeResponse getHome() {
        return new HomeResponse(
                movieApiClient.getTrendingMovies("day", 1).items(),
                movieApiClient.getPopularMovies(1).items(),
                movieApiClient.getTopRatedMovies(1).items(),
                movieApiClient.getUpcomingMovies(1).items(),
                movieApiClient.getNowPlayingMovies(1).items()
        );
    }

    @Override
    @Transactional
    public PageResponse<MovieSummaryResponse> search(String query, int page) {
        log.info("event=movie_search_started message=Buscando_filmes_no_TMDB page={}", page);
        userService.findAuthenticatedUser().ifPresent(user -> saveHistory(query, "SEARCH", user));
        return movieApiClient.searchMovies(query, page);
    }

    @Override
    public MovieDetailsResponse getMovieDetails(Long movieId) {
        return movieApiClient.getMovieDetails(movieId);
    }

    @Override
    public PageResponse<MovieSummaryResponse> getTrending(String timeWindow, int page) {
        return movieApiClient.getTrendingMovies(timeWindow, page);
    }

    @Override
    public PageResponse<MovieSummaryResponse> getPopular(int page) {
        return movieApiClient.getPopularMovies(page);
    }

    @Override
    public PageResponse<MovieSummaryResponse> getTopRated(int page) {
        return movieApiClient.getTopRatedMovies(page);
    }

    @Override
    public PageResponse<MovieSummaryResponse> getUpcoming(int page) {
        return movieApiClient.getUpcomingMovies(page);
    }

    @Override
    public PageResponse<MovieSummaryResponse> getNowPlaying(int page) {
        return movieApiClient.getNowPlayingMovies(page);
    }

    @Override
    public List<SearchSuggestionResponse> getSuggestions(String query) {
        List<MovieSummaryResponse> results = movieApiClient.searchMovies(query, 1).items();
        return results.stream()
                .limit(8)
                .map(movie -> new SearchSuggestionResponse(movie.id(), movie.title(), movie.posterPath(), movie.voteAverage(), "movie"))
                .toList();
    }

    private void saveHistory(String query, String searchType, com.pedropsy.cinesearchai.entity.UserEntity user) {
        searchHistoryRepository.save(Objects.requireNonNull(SearchHistoryEntity.builder()
                .query(query)
                .searchType(searchType)
                .user(user)
            .build()));
    }
}
