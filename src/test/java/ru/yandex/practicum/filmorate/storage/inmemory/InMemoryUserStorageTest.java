package ru.yandex.practicum.filmorate.storage.inmemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.filmorate.model.User;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryUserStorageTest {

    private InMemoryUserStorage storage;

    @BeforeEach
    void setUp() {
        storage = new InMemoryUserStorage();
    }

    @Test
    void shouldReturnEmptyListInitially() {
        assertThat(storage.findAll()).isEmpty();
    }

    @Test
    void shouldAssignSequentialIdsAndPreserveInsertionOrder() {
        User first = createUser("ivan");
        User second = createUser("alex");

        storage.create(first);
        storage.create(second);

        assertThat(first.getId()).isEqualTo(1);
        assertThat(second.getId()).isEqualTo(2);
        assertThat(storage.findAll()).containsExactly(first, second);
    }

    @Test
    void shouldOverrideProvidedIdOnCreation() {
        User existing = storage.create(createUser("ivan"));
        User incoming = createUser("alex");
        incoming.setId(existing.getId());

        User saved = storage.create(incoming);

        assertThat(saved.getId()).isEqualTo(2);
        assertThat(storage.findAll()).containsExactly(existing, saved);
    }

    @Test
    void shouldReplaceExistingUserAndReturnUpdatedVersion() {
        User original = storage.create(createUser("ivan"));
        User second = storage.create(createUser("alex"));

        User updated = createUser("ivan_updated");
        updated.setId(original.getId());

        assertThat(storage.update(updated)).hasValue(updated);
        assertThat(storage.findAll()).containsExactly(updated, second);

        User third = storage.create(createUser("pavel"));

        assertThat(third.getId()).isEqualTo(3);
    }

    @Test
    void shouldNotInsertUnknownUserOnUpdate() {
        User original = storage.create(createUser("ivan"));

        User unknown = createUser("unknown");
        unknown.setId(999);

        assertThat(storage.update(unknown)).isEmpty();
        assertThat(storage.findAll()).containsExactly(original);

        User second = storage.create(createUser("alex"));

        assertThat(second.getId()).isEqualTo(2);
    }

    @Test
    void shouldReturnUnmodifiableSnapshotOfList() {
        User first = storage.create(createUser("ivan"));
        List<User> snapshot = storage.findAll();

        User second = storage.create(createUser("alex"));

        assertThat(snapshot).containsExactly(first);

        assertThatThrownBy(() -> snapshot.add(second))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    private User createUser(String login) {
        User user = new User();
        user.setLogin(login);
        user.setEmail(login + "@example.com");
        user.setName(login);

        return user;
    }
}