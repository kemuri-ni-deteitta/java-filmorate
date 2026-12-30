package ru.yandex.practicum.filmorate.storage.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.model.Film;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryFilmStorageTest {

    private InMemoryFilmStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryFilmStorage();
    }

    @Test
    void shouldReturnEmptyListInitially() {
        assertThat(storage.findAll()).isEmpty();
    }

    @Test
    void shouldAssignSequentialIdsAndPreserveInsertionOrder() {
        Film first = createFilm("Interstellar");
        Film second = createFilm("Inception");

        storage.create(first);
        storage.create(second);

        assertThat(first.getId()).isEqualTo(1);
        assertThat(second.getId()).isEqualTo(2);
        assertThat(storage.findAll()).containsExactly(first, second);
    }

    @Test
    void shouldOverrideProvidedIdOnCreation() {
        Film existing = storage.create(createFilm("Interstellar"));
        Film incoming = createFilm("Inception");
        incoming.setId(existing.getId());

        Film saved = storage.create(incoming);

        assertThat(saved.getId()).isEqualTo(2);
        assertThat(storage.findAll()).containsExactly(existing, saved);
    }

    @Test
    void shouldReplaceExistingFilmAndReturnUpdatedVersion() {
        Film original = storage.create(createFilm("Interstellar"));
        Film second = storage.create(createFilm("Inception"));

        Film updated = createFilm("Interstellar Updated");
        updated.setId(original.getId());

        assertThat(storage.update(updated)).hasValue(updated);
        assertThat(storage.findAll()).containsExactly(updated, second);

        Film third = storage.create(createFilm("Dune"));

        assertThat(third.getId()).isEqualTo(3);
    }

    @Test
    void shouldNotInsertUnknownFilmOnUpdate() {
        Film original = storage.create(createFilm("Interstellar"));

        Film unknown = createFilm("Unknown");
        unknown.setId(999);

        assertThat(storage.update(unknown)).isEmpty();
        assertThat(storage.findAll()).containsExactly(original);

        Film second = storage.create(createFilm("Inception"));

        assertThat(second.getId()).isEqualTo(2);
    }

    @Test
    void shouldReturnUnmodifiableSnapshotOfList() {
        Film first = storage.create(createFilm("Interstellar"));
        List<Film> snapshot = storage.findAll();

        Film second = storage.create(createFilm("Inception"));

        assertThat(snapshot).containsExactly(first);

        assertThatThrownBy(() -> snapshot.add(second))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private Film createFilm(String name) {
        Film film = new Film();
        film.setName(name);
        film.setDuration(120);

        return film;
    }
}