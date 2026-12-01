package ru.poker.persistence;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO состояния стола для JSON: игроки, общие карты, фаза, банк, блайнды.
 * <p>
 * Вложенный {@link PlayerDto} описывает игрока в «плоском» виде,
 * карты — строки вида {@code "AS"}, {@code "10H"}. Это разрывает
 * циклические ссылки ({@code Pot} → {@code SidePot} → {@code Player})
 * и делает JSON читаемым.
 */
public class GameStateDto {

    /** Малый блайнд. */
    public int smallBlind;

    /** Большой блайнд. */
    public int bigBlind;

    /** Индекс дилера в списке игроков. */
    public int dealerIndex;

    /** Текущая ставка раунда. */
    public int currentBet;

    /** Минимальное повышение. */
    public int minRaise;

    /** Фаза раздачи: PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, FINISHED. */
    public String phase;

    /** Общие карты стола в виде "AS", "10H" и т.п. */
    public List<String> communityCards = new ArrayList<>();

    /** Суммарный банк (информативно; при загрузке пересчитывается из вкладов). */
    public int potTotal;

    /** Игроки за столом. */
    public List<PlayerDto> players = new ArrayList<>();

    /**
     * DTO игрока: стек, ставки, статус, рука, признак дилера.
     */
    public static class PlayerDto {

        /** Идентификатор игрока. */
        public int id;

        /** Имя игрока. */
        public String name;

        /** Стек (фишки за столом). */
        public int stack;

        /** Ставка в текущем раунде. */
        public int currentBet;

        /** Суммарный вклад в банк за раздачу. */
        public int totalBetInHand;

        /** Статус: ACTIVE, FOLDED, ALL_IN, OUT. */
        public String status;

        /** Признак дилера. */
        public boolean dealer;

        /** Карты в руке в виде "AS", "10H". */
        public List<String> hand = new ArrayList<>();
    }
}