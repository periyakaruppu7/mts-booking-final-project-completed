package com.example.mts.booking.repository;

import com.example.mts.booking.entity.Movie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MovieRepositoryTest {

    @Autowired
    private MovieRepository movieRepository;

    @Test
    void testFindByTitleContainingIgnoreCaseOrderByTitleAsc() {

        Movie m1 = new Movie();
        m1.setTitle("Leo");
        movieRepository.save(m1);

        Movie m2 = new Movie();
        m2.setTitle("Avengers");
        movieRepository.save(m2);

        Movie m3 = new Movie();
        m3.setTitle("Avatar");
        movieRepository.save(m3);

        List<Movie> result =
                movieRepository.findByTitleContainingIgnoreCaseOrderByTitleAsc("av");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("Avatar");
        assertThat(result.get(1).getTitle()).isEqualTo("Avengers");
    }
}
