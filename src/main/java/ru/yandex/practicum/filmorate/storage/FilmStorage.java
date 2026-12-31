package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.Film;

import java.util.List;
import java.util.Optional;

/**
 * Определяет контракт хранения фильмов.
 */
public interface FilmStorage {

    /**
     * Сохраняет новый фильм с назначенным хранилищем идентификатором.
     *
     * @param film сохраняемый фильм
     * @return сохранённый фильм с назначенным идентификатором
     */
    Film create(Film film);

    /**
     * Заменяет существующий фильм по его идентификатору.
     *
     * @param film новое состояние фильма
     * @return обновлённый фильм или пустой Optional, если запись отсутствует
     */
    Optional<Film> update(Film film);

    /**
     * Возвращает неизменяемый список сохранённых фильмов.
     */
    List<Film> findAll();
}