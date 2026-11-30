package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.List;

/** Punto de ensamblado de los objetos iniciales del modelo. */
public class GameSetUp {

    /** Construye el mazo estándar de Hanabi de 50 cartas (3x1, 2x2, 2x3, 2x4, 1x5 por color). */
    public Deck createStandardDeck() {
        List<Card> cards = new ArrayList<>();
        int[] distribution = {1, 1, 1, 2, 2, 3, 3, 4, 4, 5};
        for (Color color : Color.values()) {
            for (int level : distribution) {
                cards.add(new Card(level, color));
            }
        }
        return new Deck(cards, cards.size());
    }

    public Table createTable(int numPlayers) {
        Deck deck = createStandardDeck();
        return new Table(deck, numPlayers);
    }
}
