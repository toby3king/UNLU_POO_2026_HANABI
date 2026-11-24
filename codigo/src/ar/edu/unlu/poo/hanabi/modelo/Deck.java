package hanabi.model;

import java.util.List;

public class Deck extends CardCollection {

    private int deckLenght;
    public Deck(List<Card> cards,int lenght) {
        super(cards);
        this.deckLenght=lenght;
        shuffle();
    }

    @Override
    public boolean isFull() {
        return this.size() == deckLenght;
    }

    /** Extrae la carta superior del mazo, o null si está vacío. */
    public Card dealCard() {
        if (isEmpty()) return null;
        return takeCard(cards.size() - 1);
    }
    public void dealInitialCards(List<Player> players){
        for (int i=1; i<=5; i++) {
            for (Player player : players) {
                player.giveCard(this.takeCard());
            }
        }
    }
}
