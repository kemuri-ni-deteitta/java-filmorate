package ru.yandex.practicum.filmorate.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.yandex.practicum.filmorate.exception.NotFoundException;
import ru.yandex.practicum.filmorate.exception.ValidationException;
import ru.yandex.practicum.filmorate.model.User;
import ru.yandex.practicum.filmorate.storage.inmemory.InMemoryUserStorage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceTest {

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(new InMemoryUserStorage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldUseLoginAsNameOnCreation(String name) {
        User user = createUser("ivan", name);

        User saved = service.create(user);

        assertThat(saved.getName()).isEqualTo("ivan");
        assertThat(saved.getId()).isEqualTo(1);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldUseUpdatedLoginAsNameOnUpdate(String name) {
        User original = service.create(createUser("ivan", "Иван"));

        User updated = createUser("ivan_updated", name);
        updated.setId(original.getId());

        User result = service.update(updated);

        assertThat(result.getName()).isEqualTo("ivan_updated");
        assertThat(result.getId()).isEqualTo(original.getId());
        assertThat(service.findAll()).containsExactly(result);
    }

    @Test
    void shouldPreserveNonBlankName() {
        User saved = service.create(createUser("ivan", "Иван Петров"));

        assertThat(saved.getName()).isEqualTo("Иван Петров");

        User updated = createUser("ivan", "Иван Иванов");
        updated.setId(saved.getId());

        assertThat(service.update(updated).getName())
                .isEqualTo("Иван Иванов");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectInvalidIdOnUpdate(int id) {
        User user = createUser("ivan", "Иван");
        user.setId(id);

        assertThatThrownBy(() -> service.update(user))
                .isInstanceOf(ValidationException.class);

        assertThat(service.findAll()).isEmpty();
    }

    @Test
    void shouldThrowNotFoundExceptionForUnknownId() {
        User original = service.create(createUser("ivan", "Иван"));

        User unknown = createUser("unknown", "Unknown");
        unknown.setId(999);

        assertThatThrownBy(() -> service.update(unknown))
                .isInstanceOf(NotFoundException.class);

        assertThat(service.findAll()).containsExactly(original);
    }

    private User createUser(String login, String name) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setName(name);

        return user;
    }
}