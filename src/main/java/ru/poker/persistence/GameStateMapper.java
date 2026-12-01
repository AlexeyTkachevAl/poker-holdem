package ru.poker.persistence;

import ru.poker.model.Card;
import ru.poker.model.GamePhase;
import ru.poker.model.Player;
import ru.poker.model.PlayerStatus;
import ru.poker.model.PokerGame;
import ru.poker.model.Rank;
import ru.poker.model.Suit;

/**
 * Преобразование доменной модели {@link PokerGame} ↔ {@link GameStateDto}.
 * <p>
 * Здесь сосредоточено всё знание о том, как карты и игроки ложатся в JSON.
 * Доменные классы не знают о Jackson — сохранение не протекает в модель.
 */
public final class GameStateMapper {

    private GameStateMapper() {
    }

    /**
     * Снимает снимок состояния стола в DTO.
     *
     * @param game текущее состояние
     * @return DTO для JSON
     */
    public static GameStateDto toDto(PokerGame game) {
        GameStateDto dto = new GameStateDto();
        dto.smallBlind = game.getSmallBlind();
        dto.bigBlind = game.getBigBlind();
        dto.dealerIndex = game.getDealerIndex();
        dto.currentBet = game.getCurrentBet();
        dto.minRaise = game.getMinRaise();
        dto.phase = game.getPhase().name();
        dto.potTotal = game.getPot().total();

        for (Card c : game.getCommunityCards()) {
            dto.communityCards.add(cardToString(c));
        }
        for (Player p : game.getPlayers()) {
            GameStateDto.PlayerDto pd = new GameStateDto.PlayerDto();
            pd.id = p.getId();
            pd.name = p.getName();
            pd.stack = p.getStack();
            pd.currentBet = p.getCurrentBet();
            pd.totalBetInHand = p.getTotalBetInHand();
            pd.status = p.getStatus().name();
            pd.dealer = p.isDealer();
            for (Card c : p.getHand()) {
                pd.hand.add(cardToString(c));
            }
            dto.players.add(pd);
        }
        return dto;
    }

    /**
     * Восстанавливает стол из DTO.
     *
     * @param dto сохранённое состояние
     * @return новый {@link PokerGame} с восстановленными игроками,
     *         картами, фазой и пересчитанным банком
     */
    public static PokerGame fromDto(GameStateDto dto) {
        PokerGame game = new PokerGame(dto.smallBlind, dto.bigBlind);
        game.setDealerIndex(dto.dealerIndex);
        game.setCurrentBet(dto.currentBet);
        game.setMinRaise(dto.minRaise);
        game.setPhase(GamePhase.valueOf(dto.phase));

        for (String s : dto.communityCards) {
            game.getCommunityCards().add(stringToCard(s));
        }
        for (GameStateDto.PlayerDto pd : dto.players) {
            Player p = new Player(pd.id, pd.name, pd.stack);
            p.setDealer(pd.dealer);
            p.setStatus(PlayerStatus.valueOf(pd.status));
            for (String s : pd.hand) {
                p.getHand().add(stringToCard(s));
            }
            p.restoreBets(pd.currentBet, pd.totalBetInHand);
            game.addPlayer(p);
        }
        game.getPot().recalculate(game.getPlayers());
        return game;
    }

    /**
     * Карта → строка вида {@code "AS"}, {@code "10H"}.
     *
     * @param c карта
     * @return строковое представление
     */
    public static String cardToString(Card c) {
        char suitChar = switch (c.getSuit()) {
            case CLUBS -> 'C';
            case DIAMONDS -> 'D';
            case HEARTS -> 'H';
            case SPADES -> 'S';
        };
        return c.getRank().getSymbol() + suitChar;
    }

    /**
     * Строка вида {@code "AS"}, {@code "10H"} → карта.
     *
     * @param s строковое представление
     * @return карта
     * @throws IllegalArgumentException если строка некорректна
     */
    public static Card stringToCard(String s) {
        if (s == null || s.length() < 2) {
            throw new IllegalArgumentException("Некорректная карта: " + s);
        }
        char suitChar = s.charAt(s.length() - 1);
        String rankPart = s.substring(0, s.length() - 1);

        Suit suit = switch (suitChar) {
            case 'C' -> Suit.CLUBS;
            case 'D' -> Suit.DIAMONDS;
            case 'H' -> Suit.HEARTS;
            case 'S' -> Suit.SPADES;
            default -> throw new IllegalArgumentException("Неизвестная масть: " + suitChar);
        };

        Rank rank = switch (rankPart) {
            case "2" -> Rank.TWO;
            case "3" -> Rank.THREE;
            case "4" -> Rank.FOUR;
            case "5" -> Rank.FIVE;
            case "6" -> Rank.SIX;
            case "7" -> Rank.SEVEN;
            case "8" -> Rank.EIGHT;
            case "9" -> Rank.NINE;
            case "10" -> Rank.TEN;
            case "J" -> Rank.JACK;
            case "Q" -> Rank.QUEEN;
            case "K" -> Rank.KING;
            case "A" -> Rank.ACE;
            default -> throw new IllegalArgumentException("Неизвестное достоинство: " + rankPart);
        };

        return new Card(rank, suit);
    }
}