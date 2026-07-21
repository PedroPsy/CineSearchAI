package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.FavoriteMovieEntity;
import com.pedropsy.cinesearchai.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for favorite movies.
 */
public interface FavoriteMovieRepository extends JpaRepository<FavoriteMovieEntity, Long> {

    Optional<FavoriteMovieEntity> findByMovieId(Long movieId);

    Optional<FavoriteMovieEntity> findByUserAndMovieId(UserEntity user, Long movieId);

    List<FavoriteMovieEntity> findAllByOrderByCreatedAtDesc();

    List<FavoriteMovieEntity> findAllByUserOrderByCreatedAtDesc(UserEntity user);

    boolean existsByMovieId(Long movieId);

    boolean existsByUserAndMovieId(UserEntity user, Long movieId);
}
