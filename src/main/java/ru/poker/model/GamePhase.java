package ru.poker.model;

/**
 * Фазы раздачи в Техасском холдеме.
 */
public enum GamePhase {
    PRE_FLOP,
    FLOP,
    TURN,
    RIVER,
    SHOWDOWN,
    FINISHED
}