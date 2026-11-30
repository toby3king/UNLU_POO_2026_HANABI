package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

public class Deck extends CardCollection {
    private final int deckLength;

    public Deck(List<Card> cards, int length) {
        super(cards);
        this.deckLength = length;
        shuffle();
    }

    @Override
    public boolean isFull() {
        return this.size() >= deckLength;
    }

    public Card dealCard() {
        if (isEmpty()) return null;
        return takeCard(cards.size() - 1);
    }

    public void dealInitialCards(List<Player> players, int cardsPerPlayer) {
        for (int i = 0; i < cardsPerPlayer; i++) {
            for (Player player : players) {
                Card dealt = dealCard();
                if (dealt != null) {
                    player.giveCard(dealt);
                }
            }
        }
    }
}
