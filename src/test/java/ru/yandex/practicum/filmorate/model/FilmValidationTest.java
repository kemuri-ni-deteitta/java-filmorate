package ru.yandex.practicum.filmorate.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Проверяет ограничения Bean Validation модели {@link Film},
 * включая граничные значения допустимой длины описания
 * и продолжительности фильма.
 */
class FilmValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private Film film;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        film = new Film();
        film.setName("Interstellar");
        film.setDuration(169);
    }

    @Test
    void shouldAcceptValidFilmWithoutIdDescriptionAndReleaseDate() {
        assertThat(validator.validate(film)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectBlankName(String name) {
        film.setName(name);

        assertThat(validator.validate(film)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("name");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 199, 200})
    void shouldAcceptDescriptionWithinLimit(int length) {
        film.setDescription("а".repeat(length));

        assertThat(validator.validate(film)).isEmpty();
    }

    @Test
    void shouldRejectDescriptionLongerThan200Characters() {
        film.setDescription("а".repeat(201));

        assertThat(validator.validate(film)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("description");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void shouldRejectNonPositiveDuration(int duration) {
        film.setDuration(duration);

        assertThat(validator.validate(film)).extracting(violation -> violation.getPropertyPath().toString()).containsOnly("duration");
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 120})
    void shouldAcceptPositiveDuration(int duration) {
        film.setDuration(duration);

        assertThat(validator.validate(film)).isEmpty();
    }


}