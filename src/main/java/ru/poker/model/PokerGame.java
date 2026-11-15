package ru.poker.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Состояние стола: игроки, общие карты, фаза, банк.
 * Механика не печатает в консоль — только хранит состояние.
 */
public class PokerGame {

    private final List<Player> players = new ArrayList<>();
    private final List<Card> communityCards = new ArrayList<>();
    private final Pot pot = new Pot();
    private GamePhase phase = GamePhase.FINISHED;
    private int currentBet;
    private int minRaise;
    private int dealerIndex;
    private final int smallBlind;
    private final int bigBlind;

    public PokerGame(int smallBlind, int bigBlind) {
        this.smallBlind = smallBlind;
        this.bigBlind = bigBlind;
    }

    public List<Player> getPlayers() { return players; }
    public List<Card> getCommunityCards() { return communityCards; }
    public Pot getPot() { return pot; }
    public GamePhase getPhase() { return phase; }
    public int getCurrentBet() { return currentBet; }
    public int getMinRaise() { return minRaise; }
    public int getDealerIndex() { return dealerIndex; }
    public int getSmallBlind() { return smallBlind; }
    public int getBigBlind() { return bigBlind; }

    public void setPhase(GamePhase phase) { this.phase = phase; }
    public void setCurrentBet(int currentBet) { this.currentBet = currentBet; }
    public void setMinRaise(int minRaise) { this.minRaise = minRaise; }
    public void setDealerIndex(int dealerIndex) { this.dealerIndex = dealerIndex; }

    public void addPlayer(Player p) { players.add(p); }
}