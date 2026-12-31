package ru.yandex.practicum.filmorate.storage;

import ru.yandex.practicum.filmorate.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Определяет контракт хранения пользователей.
 */
public interface UserStorage {

    /**
     * Сохраняет нового пользователя с назначенным хранилищем идентификатором.
     *
     * @param user сохраняемый пользователь
     * @return сохранённый пользователь с назначенным идентификатором
     */
    User create(User user);

    /**
     * Заменяет существующего пользователя по его идентификатору.
     *
     * @param user новое состояние пользователя
     * @return обновлённый пользователь или пустой Optional, если запись отсутствует
     */
    Optional<User> update(User user);

    /**
     * Возвращает неизменяемый список сохранённых пользователей.
     */
    List<User> findAll();
}