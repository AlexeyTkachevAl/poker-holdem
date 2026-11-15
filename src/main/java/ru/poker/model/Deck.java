package ru.poker.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Колода из 52 карт (4 масти × 13 достоинств).
 * <p>
 * Ключевое свойство — <b>воспроизводимость</b>: перемешивание выполняется
 * через переданный извне {@link Random}. Если два экземпляра {@code Deck}
 * созданы с генераторами, инициализированными одинаковым зерном, и оба
 * вызвали {@link #shuffle()}, порядок карт будет одинаковым. Это требование
 * задания: «один и тот же посев даёт одну и ту же партию».
 * <p>
 * Класс не создаёт {@code new Random()} внутри себя — это было бы нарушением
 * воспроизводимости, потому что зерно было бы неподконтрольно.
 */
public class Deck {

    /** Все карты колоды. Верх колоды — последний элемент списка. */
    private final List<Card> cards = new ArrayList<>();

    /** Общий генератор, переданный из движка. */
    private final Random random;

    /**
     * Создаёт колоду из 52 карт в фиксированном порядке (без перемешивания).
     * <p>
     * Чтобы начать раздачу, нужно явно вызвать {@link #shuffle()}.
     *
     * @param random генератор случайных чисел, общий для всей партии;
     *               не {@code null}
     */
    public Deck(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("random не может быть null");
        }
        this.random = random;
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
    }

    /**
     * Перемешивает колоду.
     * <p>
     * Используется {@link Collections#shuffle(List, Random)} — стандартный
     * алгоритм Фишера—Йетса. Результат детерминирован при фиксированном
     * состоянии {@link #random}.
     */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Снимает верхнюю карту колоды.
     *
     * @return снятая карта
     * @throws IllegalStateException если колода пуста
     */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста: нельзя снять карту");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * @return количество оставшихся карт
     */
    public int size() {
        return cards.size();
    }

    /**
     * Возвращает копию текущего содержимого колоды — для тестов и отладки.
     * Изменение возвращённого списка не влияет на колоду.
     *
     * @return неизменяемая копия списка карт в текущем порядке
     */
    public List<Card> snapshot() {
        return List.copyOf(cards);
    }
}