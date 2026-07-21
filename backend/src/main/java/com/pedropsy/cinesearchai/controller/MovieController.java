package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.HomeResponse;
import com.pedropsy.cinesearchai.dto.MovieDetailsResponse;
import com.pedropsy.cinesearchai.dto.MovieSummaryResponse;
import com.pedropsy.cinesearchai.dto.PageResponse;
import com.pedropsy.cinesearchai.dto.SearchSuggestionResponse;
import com.pedropsy.cinesearchai.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Exposes movie browsing, search, and detail endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/movies", "/movies"})
@Tag(name = "Movies")
public class MovieController {

    private final MovieService movieService;

    @GetMapping("/home")
    @Operation(summary = "Load the home page movie carousels")
    public HomeResponse home() {
        return movieService.getHome();
    }

    @GetMapping("/search")
    @Operation(summary = "Search movies by query")
    public PageResponse<MovieSummaryResponse> search(@RequestParam String query,
                                                     @RequestParam(defaultValue = "1") int page) {
        return movieService.search(query, page);
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get autocomplete suggestions")
    public List<SearchSuggestionResponse> suggestions(@RequestParam String query) {
        return movieService.getSuggestions(query);
    }

    @GetMapping("/{movieId}")
    @Operation(summary = "Load movie details")
    public MovieDetailsResponse details(@PathVariable Long movieId) {
        return movieService.getMovieDetails(movieId);
    }

    @GetMapping("/trending")
    public PageResponse<MovieSummaryResponse> trending(@RequestParam(defaultValue = "day") String timeWindow,
                                                       @RequestParam(defaultValue = "1") int page) {
        return movieService.getTrending(timeWindow, page);
    }

    @GetMapping("/popular")
    public PageResponse<MovieSummaryResponse> popular(@RequestParam(defaultValue = "1") int page) {
        return movieService.getPopular(page);
    }

    @GetMapping("/top-rated")
    public PageResponse<MovieSummaryResponse> topRated(@RequestParam(defaultValue = "1") int page) {
        return movieService.getTopRated(page);
    }

    @GetMapping("/upcoming")
    public PageResponse<MovieSummaryResponse> upcoming(@RequestParam(defaultValue = "1") int page) {
        return movieService.getUpcoming(page);
    }

    @GetMapping("/now-playing")
    public PageResponse<MovieSummaryResponse> nowPlaying(@RequestParam(defaultValue = "1") int page) {
        return movieService.getNowPlaying(page);
    }
}
