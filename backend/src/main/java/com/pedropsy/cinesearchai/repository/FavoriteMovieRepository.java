package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.FavoriteMovieEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for favorite movies.
 */
public interface FavoriteMovieRepository extends JpaRepository<FavoriteMovieEntity, Long> {

    Optional<FavoriteMovieEntity> findByMovieId(Long movieId);

    List<FavoriteMovieEntity> findAllByOrderByCreatedAtDesc();

    boolean existsByMovieId(Long movieId);
}
