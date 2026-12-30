package ru.yandex.practicum.filmorate.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.List;

/**
 * Управляет операциями с пользователями и нормализацией их отображаемых имён.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserStorage userStorage;

    public User create(User user) {
        normalizeName(user);

        User savedUser = userStorage.create(user);

        log.info("User created: id={}", savedUser.getId());

        return savedUser;
    }

    /**
     * Обновляет существующего пользователя с нормализацией отображаемого имени.
     *
     * @throws ValidationException если идентификатор недопустим
     * @throws NotFoundException   если пользователь с указанным идентификатором отсутствует
     */
    public User update(User user) {
        validateId(user.getId());
        normalizeName(user);

        User updatedUser = userStorage.update(user).orElseThrow(() -> new NotFoundException("Пользователь с id " + user.getId() + " не найден"));

        log.info("User updated: id={}", updatedUser.getId());

        return updatedUser;
    }

    public List<User> findAll() {
        return userStorage.findAll();
    }

    private void validateId(int id) {
        if (id <= 0) {
            throw new ValidationException("Идентификатор пользователя должен быть положительным");
        }
    }

    /**
     * Использует логин в качестве отображаемого имени, если имя не задано.
     */
    private void normalizeName(User user) {
        if (user.getName() == null || user.getName().isBlank()) {
            user.setName(user.getLogin());
        }
    }
}