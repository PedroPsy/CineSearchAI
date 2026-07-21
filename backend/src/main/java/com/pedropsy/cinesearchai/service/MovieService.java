package com.pedropsy.cinesearchai.service;

import com.pedropsy.cinesearchai.dto.HomeResponse;
import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.dto.PageResponse;
import com.pedropsy.cinesearchai.dto.SearchSuggestionResponse;

import java.util.List;

/**
 * Coordinates movie retrieval, home sections, search, and intelligent lookup behaviors.
 */
public interface MovieService {

    HomeResponse getHome();

    PageResponse<MovieSummaryResponse> search(String query, int page);

    MovieDetailsResponse getMovieDetails(Long movieId);

    PageResponse<MovieSummaryResponse> getTrending(String timeWindow, int page);

    PageResponse<MovieSummaryResponse> getPopular(int page);

    PageResponse<MovieSummaryResponse> getTopRated(int page);

    PageResponse<MovieSummaryResponse> getUpcoming(int page);

    PageResponse<MovieSummaryResponse> getNowPlaying(int page);

    List<SearchSuggestionResponse> getSuggestions(String query);
}
