package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.Film;
import ru.yandex.practicum.filmorate.storage.FilmStorage;

import java.time.LocalDate;
import java.util.List;

/**
 * Управляет операциями с фильмами и проверяет допустимость их даты выхода.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FilmService {

    private static final LocalDate MIN_RELEASE_DATE = LocalDate.of(1895, 12, 28);

    private final FilmStorage filmStorage;

    public Film create(Film film) {
        validateReleaseDate(film.getReleaseDate());

        Film savedFilm = filmStorage.create(film);

        log.info("Film created: id={}", savedFilm.getId());

        return savedFilm;
    }

    /**
     * Обновляет существующий фильм с сохранением его идентификатора.
     *
     * @throws ValidationException если идентификатор или дата выхода недопустимы
     * @throws NotFoundException если фильм с указанным идентификатором отсутствует
     */
    public Film update(Film film) {
        validateId(film.getId());
        validateReleaseDate(film.getReleaseDate());

        Film updatedFilm = filmStorage.update(film)
                .orElseThrow(() -> new NotFoundException(
                        "Фильм с id " + film.getId() + " не найден"
                ));

        log.info("Film updated: id={}", updatedFilm.getId());

        return updatedFilm;
    }

    public List<Film> findAll() {
        return filmStorage.findAll();
    }

    private void validateId(int id) {
        if (id <= 0) {
            throw new ValidationException(
                    "Идентификатор фильма должен быть положительным"
            );
        }
    }

    private void validateReleaseDate(LocalDate releaseDate) {
        if (releaseDate != null && releaseDate.isBefore(MIN_RELEASE_DATE)) {
            throw new ValidationException(
                    "Дата выхода фильма не может быть раньше 28 декабря 1895 года"
            );
        }
    }
}