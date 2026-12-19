package ru.poker.engine;

/**
 * Базовое исключение для нарушений правил игры.
 * Наследуется от RuntimeException, чтобы не загромождать сигнатуры методов.
 */
public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }
}