package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.inmemory.InMemoryFilmStorage;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FilmServiceTest {

    private FilmService service;

    @BeforeEach
    void setUp() {
        service = new FilmService(new InMemoryFilmStorage());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"1895-12-28", "1895-12-29", "2999-01-01"})
    void shouldAcceptAllowedReleaseDate(String releaseDate) {
        LocalDate date = releaseDate == null ? null : LocalDate.parse(releaseDate);

        Film saved = service.create(createFilm("Interstellar", date));

        assertThat(saved.getId()).isEqualTo(1);
        assertThat(saved.getReleaseDate()).isEqualTo(date);

        Film updated = createFilm("Updated film", date);
        updated.setId(saved.getId());

        assertThat(service.update(updated)).isSameAs(updated);
        assertThat(service.findAll()).containsExactly(updated);
    }

    @Test
    void shouldRejectTooEarlyReleaseDateOnCreation() {
        Film invalid = createFilm("Film", LocalDate.of(1895, 12, 27));

        assertThatThrownBy(() -> service.create(invalid)).isInstanceOf(ValidationException.class);

        assertThat(service.findAll()).isEmpty();

        Film saved = service.create(createFilm("Interstellar", null));

        assertThat(saved.getId()).isEqualTo(1);
    }

    @Test
    void shouldRejectTooEarlyReleaseDateOnUpdate() {
        Film original = service.create(createFilm("Interstellar", LocalDate.of(2014, 11, 7)));

        Film invalid = createFilm("Updated film", LocalDate.of(1895, 12, 27));
        invalid.setId(original.getId());

        assertThatThrownBy(() -> service.update(invalid)).isInstanceOf(ValidationException.class);

        assertThat(service.findAll()).extracting(Film::getName).containsExactly("Interstellar");

        assertThat(service.findAll()).extracting(Film::getReleaseDate).containsExactly(LocalDate.of(2014, 11, 7));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectInvalidIdOnUpdate(int id) {
        Film film = createFilm("Interstellar", null);
        film.setId(id);

        assertThatThrownBy(() -> service.update(film)).isInstanceOf(ValidationException.class);

        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void shouldThrowNotFoundExceptionForUnknownId() {
        Film original = service.create(createFilm("Interstellar", null));

        Film unknown = createFilm("Unknown", null);
        unknown.setId(999);

        assertThatThrownBy(() -> service.update(unknown)).isInstanceOf(NotFoundException.class);

        assertThat(service.findAll()).containsExactly(original);
    }

    @Test
    void shouldValidateReleaseDateBeforeCheckingExistence() {
        Film film = createFilm("Unknown", LocalDate.of(1895, 12, 27));
        film.setId(999);

        assertThatThrownBy(() -> service.update(film)).isInstanceOf(ValidationException.class);
    }

    private Film createFilm(String name, LocalDate releaseDate) {
        Film film = new Film();
        film.setName(name);
        film.setDuration(120);
        film.setReleaseDate(releaseDate);

        return film;
    }
}