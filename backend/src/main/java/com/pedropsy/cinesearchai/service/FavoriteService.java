package com.pedropsy.cinesearchai.service;

import com.pedropsy.cinesearchai.dto.FavoriteRequest;
import com.pedropsy.cinesearchai.dto.FavoriteResponse;

import java.util.List;

/**
 * Encapsulates favorite movie persistence and retrieval.
 */
public interface FavoriteService {

    FavoriteResponse addFavorite(FavoriteRequest request);

    void removeFavorite(Long movieId);

    List<FavoriteResponse> listFavorites();

    boolean isFavorite(Long movieId);
}
