package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;


public class Player implements IPlayer {
    private static  int ID =1;

    private final int playerId;
    private final PlayerHand hand;
    private final String name;
    private final int age;

    public Player(int age, String name, int maxHandSize) {
        this.playerId = ID++;
        this.hand = new PlayerHand(maxHandSize);
        this.name = name;
        this.age = age;
    }

    public boolean giveCard(Card card) {
        return hand.putCard(card);
    }

    public boolean removeCard(Card card) {
        return hand.takeCard(card);
    }

    public Card removeCardAt(int index) {
        return hand.takeCardAt(index);
    }

    public Card getCardAt(int index) {
        if (index < 0 || index >= hand.size()) return null;
        return hand.viewCard(index);
    }

    public boolean moveCard(int fromIndex, int toIndex) {
        return hand.moveCard(fromIndex, toIndex);
    }

    public boolean inHand(ICard card) {
        if (!(card instanceof Card concreteCard)) return false;
        for (int i = 0; i < hand.size(); i++) {
            if (hand.viewCard(i).equals(concreteCard)) return true;
        }
        return false;
    }

    public int remainingCards() {
        return hand.size();
    }

    public List<Card> getHand() {
        return hand.getHand();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getId() {
        return playerId;
    }

    @Override
    public int getAge() {
        return age;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof IPlayer other)) return false;
        return playerId == other.getId();
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(playerId);
    }
}
