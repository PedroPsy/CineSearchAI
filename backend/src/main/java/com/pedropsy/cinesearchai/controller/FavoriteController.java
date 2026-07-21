package com.pedropsy.cinesearchai.controller;

import com.pedropsy.cinesearchai.dto.FavoriteRequest;
import com.pedropsy.cinesearchai.dto.FavoriteResponse;
import com.pedropsy.cinesearchai.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Manages favorite movie persistence endpoints.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping({"/api/v1/favorites", "/favorites"})
@Tag(name = "Favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @GetMapping
    @Operation(summary = "List favorite movies")
    public List<FavoriteResponse> list() {
        return favoriteService.listFavorites();
    }

    @PostMapping
    @Operation(summary = "Add a favorite movie")
    public ResponseEntity<FavoriteResponse> add(@Valid @RequestBody FavoriteRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(favoriteService.addFavorite(request));
    }

    @DeleteMapping("/{movieId}")
    @Operation(summary = "Remove a favorite movie")
    public ResponseEntity<Void> remove(@PathVariable Long movieId) {
        favoriteService.removeFavorite(movieId);
        return ResponseEntity.noContent().build();
    }
}
