package ru.yandex.practicum.filmorate.storage.inmemory;

import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Хранит фильмы в оперативной памяти с сохранением порядка добавления.
 */
@Repository
public class InMemoryFilmStorage implements FilmStorage {

    private final Map<Integer, Film> films = new LinkedHashMap<>();

    private int nextId = 1;

    @Override
    public Film create(Film film) {
        film.setId(nextId++);
        films.put(film.getId(), film);

        return film;
    }

    @Override
    public Optional<Film> update(Film film) {
        Film previousFilm = films.replace(film.getId(), film);

        return previousFilm == null
                ? Optional.empty()
                : Optional.of(film);
    }

    @Override
    public List<Film> findAll() {
        return List.copyOf(films.values());
    }
}