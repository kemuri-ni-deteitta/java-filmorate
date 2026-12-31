package ru.yandex.practicum.filmorate.storage.inmemory;

import org.springframework.stereotype.Repository;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.UserStorage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Хранит пользователей в оперативной памяти с сохранением порядка добавления.
 */
@Repository
public class InMemoryUserStorage implements UserStorage {

    private final Map<Integer, User> users = new LinkedHashMap<>();

    private int nextId = 1;

    @Override
    public User create(User user) {
        user.setId(nextId++);
        users.put(user.getId(), user);

        return user;
    }

    @Override
    public Optional<User> update(User user) {
        User previousUser = users.replace(user.getId(), user);

        return previousUser == null
                ? Optional.empty()
                : Optional.of(user);
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(users.values());
    }
}