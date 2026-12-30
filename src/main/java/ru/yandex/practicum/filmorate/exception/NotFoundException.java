package ru.yandex.practicum.filmorate.exception;

/**
 * Сигнализирует об отсутствии запрошенной сущности в хранилище.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}