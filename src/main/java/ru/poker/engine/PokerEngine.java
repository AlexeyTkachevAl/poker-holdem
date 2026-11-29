package ru.poker.engine;

import ru.poker.model.*;
import ru.poker.player.PlayerStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Движок Техасского холдема. Не пишет в консоль: возвращает события
 * через {@link #getEvents()} и состояние через {@link #getGame()}.
 */
public class PokerEngine {

    private final PokerGame game;
    private final Deck deck;
    private final Map<Integer, PlayerStrategy> strategies;
    private final List<GameEvent> events = new ArrayList<>();
    private final List<Action> actionLog = new ArrayList<>();

    public PokerEngine(List<Player> players, Map<Integer, PlayerStrategy> strategies,
                       Random random, int smallBlind, int bigBlind) {
        this.game = new PokerGame(smallBlind, bigBlind);
        players.forEach(game::addPlayer);
        this.strategies = strategies;
        this.deck = new Deck(random);
    }

    public PokerGame getGame() { return game; }
    public List<GameEvent> getEvents() { return events; }
    public List<Action> getActionLog() { return actionLog; }

    private void emit(String msg) {
        events.add(new GameEvent(msg));
    }

    /**
     * Полная раздача: раздача карт, 4 круга торговли, вскрытие.
     * @return список событий раздачи
     */
    public List<GameEvent> playHand() {
        events.clear();
        actionLog.clear();
        resetHand();
        dealHoleCards();
        postBlinds();
        game.setPhase(GamePhase.PRE_FLOP);

        runBettingRound(firstToActPreFlop());

        if (countActive() > 1) {
            dealFlop();
            runBettingRound(firstToActPostFlop());
        }
        if (countActive() > 1) {
            dealTurn();
            runBettingRound(firstToActPostFlop());
        }
        if (countActive() > 1) {
            dealRiver();
            runBettingRound(firstToActPostFlop());
        }
        if (countActive() > 1) {
            showdown();
        } else {
            awardToLastActive();
        }
        game.setPhase(GamePhase.FINISHED);
        return List.copyOf(events);
    }

    private void resetHand() {
        deck.shuffle();
        for (Player p : game.getPlayers()) {
            p.resetForNewHand();
        }
        game.getCommunityCards().clear();
        game.setCurrentBet(0);
        game.setMinRaise(game.getBigBlind());
        // Ротация дилера
        int players = game.getPlayers().size();
        game.setDealerIndex((game.getDealerIndex() + 1) % players);
        for (int i = 0; i < players; i++) {
            game.getPlayers().get(i).setDealer(i == game.getDealerIndex());
        }
        emit("Новая раздача. Дилер: " + game.getPlayers().get(game.getDealerIndex()).getName());
    }

    private void dealHoleCards() {
        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < game.getPlayers().size(); i++) {
                int idx = (game.getDealerIndex() + 1 + i) % game.getPlayers().size();
                Player p = game.getPlayers().get(idx);
                if (p.getStatus() != PlayerStatus.OUT) {
                    p.getHand().add(deck.draw());
                }
            }
        }
        emit("Карты розданы");
    }

    private void postBlinds() {
        int n = game.getPlayers().size();
        if (n < 2) return;
        int sbIndex = (game.getDealerIndex() + 1) % n;
        int bbIndex = (game.getDealerIndex() + 2) % n;

        Player sb = game.getPlayers().get(sbIndex);
        Player bb = game.getPlayers().get(bbIndex);

        int sbPaid = sb.bet(game.getSmallBlind());
        emit(sb.getName() + " ставит малый блайнд " + sbPaid);
        int bbPaid = bb.bet(game.getBigBlind());
        emit(bb.getName() + " ставит большой блайнд " + bbPaid);

        game.setCurrentBet(Math.max(sb.getCurrentBet(), bb.getCurrentBet()));
    }

    private int firstToActPreFlop() {
        int n = game.getPlayers().size();
        return (game.getDealerIndex() + 3) % n;
    }

    private int firstToActPostFlop() {
        int n = game.getPlayers().size();
        return (game.getDealerIndex() + 1) % n;
    }

    private void runBettingRound(int startIndex) {
        int n = game.getPlayers().size();
        int actedSinceLastRaise = 0;
        int idx = startIndex;
        int safety = 0;
        boolean roundDone = false;

        while (!roundDone && safety++ < 1000) {
            // Если остался только один активный игрок (или все сбросили) — торговля окончена
            if (countActive() <= 1) {
                roundDone = true;
                break;
            }

            Player p = game.getPlayers().get(idx);
            if (p.getStatus() == PlayerStatus.ACTIVE) {
                Action action = strategies.get(p.getId()).decide(p, game);
                applyAction(p, action);
                actedSinceLastRaise++;
                if (action.type() == ActionType.RAISE || action.type() == ActionType.ALL_IN) {
                    actedSinceLastRaise = 1;
                }
            }
            idx = (idx + 1) % n;

            if (allActiveMatched() && actedSinceLastRaise >= countActive()) {
                roundDone = true;
            }
        }
    }

    private boolean allActiveMatched() {
        for (Player p : game.getPlayers()) {
            if (p.getStatus() == PlayerStatus.ACTIVE && p.getCurrentBet() < game.getCurrentBet()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Применяет действие. Недопустимое действие бросает {@link IllegalStateException}.
     */
    public void applyAction(Player p, Action action) {
        if (p.getStatus() != PlayerStatus.ACTIVE) {
            throw new IllegalStateException("Игрок " + p.getName() + " не может действовать");
        }
        switch (action.type()) {
            case FOLD -> {
                p.fold();
                emit(p.getName() + " сбрасывает");
            }
            case CHECK -> {
                if (p.getCurrentBet() < game.getCurrentBet()) {
                    throw new IllegalStateException("Нельзя чекнуть: есть ставка " + game.getCurrentBet());
                }
                emit(p.getName() + " чек");
            }
            case CALL -> {
                int toCall = game.getCurrentBet() - p.getCurrentBet();
                int paid = p.bet(toCall);
                emit(p.getName() + " коллирует " + paid);
            }
            case RAISE -> {
                int newLevel = action.amount();
                if (newLevel < game.getCurrentBet() + game.getMinRaise()) {
                    throw new IllegalStateException(
                            "Минимальное повышение до " + (game.getCurrentBet() + game.getMinRaise())
                                    + ", запрошено " + newLevel);
                }
                int toPay = newLevel - p.getCurrentBet();
                int paid = p.bet(toPay);
                int realLevel = p.getCurrentBet();
                if (realLevel > game.getCurrentBet()) {
                    game.setMinRaise(realLevel - game.getCurrentBet());
                    game.setCurrentBet(realLevel);
                }
                emit(p.getName() + " повышает до " + game.getCurrentBet() + " (" + paid + ")");
            }
            case ALL_IN -> {
                int paid = p.bet(p.getStack());
                if (p.getCurrentBet() > game.getCurrentBet()) {
                    game.setMinRaise(p.getCurrentBet() - game.getCurrentBet());
                    game.setCurrentBet(p.getCurrentBet());
                }
                emit(p.getName() + " идёт ва-банк " + paid);
            }
        }
        actionLog.add(action);
        game.getPot().recalculate(game.getPlayers());
    }

    private void dealFlop() {
        game.setPhase(GamePhase.FLOP);
        resetRoundBets();
        game.getCommunityCards().add(deck.draw());
        game.getCommunityCards().add(deck.draw());
        game.getCommunityCards().add(deck.draw());
        emit("Флоп: " + game.getCommunityCards());
    }

    private void dealTurn() {
        game.setPhase(GamePhase.TURN);
        resetRoundBets();
        game.getCommunityCards().add(deck.draw());
        emit("Тёрн: " + game.getCommunityCards());
    }

    private void dealRiver() {
        game.setPhase(GamePhase.RIVER);
        resetRoundBets();
        game.getCommunityCards().add(deck.draw());
        emit("Ривер: " + game.getCommunityCards());
    }

    private void resetRoundBets() {
        for (Player p : game.getPlayers()) {
            p.clearRoundBet();
        }
        game.setCurrentBet(0);
        game.setMinRaise(game.getBigBlind());
        game.getPot().recalculate(game.getPlayers());
    }

    private int countActive() {
        int c = 0;
        for (Player p : game.getPlayers()) {
            if (p.getStatus() == PlayerStatus.ACTIVE || p.getStatus() == PlayerStatus.ALL_IN) {
                c++;
            }
        }
        return c;
    }

    private void showdown() {
        game.setPhase(GamePhase.SHOWDOWN);
        emit("Вскрытие");
        game.getPot().recalculate(game.getPlayers());

        for (SidePot sp : game.getPot().getSidePots()) {
            Player best = null;
            HandResult bestHand = null;
            List<Player> winners = new ArrayList<>();
            for (Player p : sp.getEligible()) {
                List<Card> seven = new ArrayList<>(p.getHand());
                seven.addAll(game.getCommunityCards());
                HandResult hr = HandEvaluator.evaluate(seven);
                if (bestHand == null || hr.compareTo(bestHand) > 0) {
                    bestHand = hr;
                    winners.clear();
                    winners.add(p);
                } else if (hr.compareTo(bestHand) == 0) {
                    winners.add(p);
                }
            }
            if (winners.isEmpty()) continue;
            int share = sp.getAmount() / winners.size();
            int remainder = sp.getAmount() % winners.size();
            for (int i = 0; i < winners.size(); i++) {
                int amount = share + (i == 0 ? remainder : 0);
                winners.get(i).winPot(amount);
                emit(winners.get(i).getName() + " забирает " + amount + " (" + bestHand + ")");
            }
        }
    }

    private void awardToLastActive() {
        Player last = null;
        for (Player p : game.getPlayers()) {
            if (p.getStatus() == PlayerStatus.ACTIVE || p.getStatus() == PlayerStatus.ALL_IN) {
                last = p;
            }
        }
        if (last != null) {
            game.getPot().recalculate(game.getPlayers());
            int total = game.getPot().total();
            last.winPot(total);
            emit(last.getName() + " забирает банк " + total + " без вскрытия");
        }
    }
}