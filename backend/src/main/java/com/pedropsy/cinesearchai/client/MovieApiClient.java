package com.pedropsy.cinesearchai.client;

import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.dto.PageResponse;

/**
 * Boundary for all TMDb access so services never depend on HTTP details.
 */
public interface MovieApiClient {

    PageResponse<MovieSummaryResponse> searchMovies(String query, int page);

    PageResponse<MovieSummaryResponse> getTrendingMovies(String timeWindow, int page);

    PageResponse<MovieSummaryResponse> getPopularMovies(int page);

    PageResponse<MovieSummaryResponse> getTopRatedMovies(int page);

    PageResponse<MovieSummaryResponse> getUpcomingMovies(int page);

    PageResponse<MovieSummaryResponse> getNowPlayingMovies(int page);

    MovieDetailsResponse getMovieDetails(Long movieId);
}
