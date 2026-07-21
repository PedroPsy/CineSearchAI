package com.pedropsy.cinesearchai.repository;

import com.pedropsy.cinesearchai.entity.FavoriteMovieEntity;
import com.pedropsy.cinesearchai.entity.UserEntity;
import com.pedropsy.cinesearchai.integration.PostgresRedisIntegrationTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class FavoriteMovieRepositoryIntegrationTest extends PostgresRedisIntegrationTestSupport {

    @Autowired private UserRepository userRepository;
    @Autowired private FavoriteMovieRepository favoriteMovieRepository;

    @Test
    void savesAndFindsFavoritesOnlyForTheirOwner() {
        UserEntity firstUser = saveUser("first@example.com");
        UserEntity secondUser = saveUser("second@example.com");
        favoriteMovieRepository.save(FavoriteMovieEntity.builder().user(firstUser).movieId(10L).title("Movie").build());

        assertThat(favoriteMovieRepository.findByUserAndMovieId(firstUser, 10L)).isPresent();
        assertThat(favoriteMovieRepository.findByUserAndMovieId(secondUser, 10L)).isEmpty();
        assertThat(favoriteMovieRepository.findAllByUserOrderByCreatedAtDesc(firstUser)).hasSize(1);
    }

    private UserEntity saveUser(String email) {
        return userRepository.save(UserEntity.builder().name("Test").email(email).password("hash").build());
    }
}
