package com.pedropsy.cinesearchai.service.impl;

import com.pedropsy.cinesearchai.dto.FavoriteRequest;
import com.pedropsy.cinesearchai.dto.FavoriteResponse;
import com.pedropsy.cinesearchai.entity.FavoriteMovieEntity;
import com.pedropsy.cinesearchai.repository.FavoriteMovieRepository;
import com.pedropsy.cinesearchai.service.FavoriteService;
import com.pedropsy.cinesearchai.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handles persistence of favorite movies.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMovieRepository favoriteMovieRepository;
    private final UserService userService;

    @Override
    @Transactional
    public FavoriteResponse addFavorite(FavoriteRequest request) {
        var user = userService.getAuthenticatedUser();
        FavoriteMovieEntity entity = favoriteMovieRepository.findByUserAndMovieId(user, request.movieId())
                .orElseGet(FavoriteMovieEntity::new);
        entity.setUser(user);
        entity.setMovieId(request.movieId());
        entity.setTitle(request.title());
        entity.setPosterPath(request.posterPath());
        entity.setVoteAverage(request.voteAverage());
        entity.setReleaseDate(request.releaseDate());
        FavoriteMovieEntity saved = favoriteMovieRepository.save(entity);
        log.info("event=favorite_saved userId={} movieId={}", user.getId(), saved.getMovieId());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void removeFavorite(Long movieId) {
        favoriteMovieRepository.findByUserAndMovieId(userService.getAuthenticatedUser(), movieId)
                .ifPresent(favoriteMovieRepository::delete);
    }

    @Override
    public List<FavoriteResponse> listFavorites() {
        return favoriteMovieRepository.findAllByUserOrderByCreatedAtDesc(userService.getAuthenticatedUser()).stream().map(this::toResponse).toList();
    }

    @Override
    public boolean isFavorite(Long movieId) {
        return favoriteMovieRepository.existsByUserAndMovieId(userService.getAuthenticatedUser(), movieId);
    }

    private FavoriteResponse toResponse(FavoriteMovieEntity entity) {
        return new FavoriteResponse(
                entity.getId(),
                entity.getMovieId(),
                entity.getTitle(),
                entity.getPosterPath(),
                entity.getVoteAverage(),
                entity.getReleaseDate(),
                entity.getCreatedAt()
        );
    }
}
