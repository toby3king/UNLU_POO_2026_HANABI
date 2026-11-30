package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.List;

/** Punto de ensamblado de los objetos iniciales del modelo: arma el mazo y la mesa. */
public class GameSetUp {

    /**
     * Construye el mazo estándar de Hanabi de 50 cartas (3x1, 2x2, 2x3, 2x4, 1x5 por color).
     *
     * <p>El arreglo {@code distribution} lista los números de las 10 cartas de un color:
     * tres 1, dos 2, dos 3, dos 4 y un 5. Se repite para cada uno de los 5 colores
     * (5 x 10 = 50 cartas). El {@link Deck} las mezcla al crearse.</p>
     *
     * @return un mazo nuevo y mezclado con las 50 cartas
     */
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

    /**
     * Crea la mesa de juego lista para registrar jugadores: arma el mazo estándar y se lo
     * pasa a una {@link Table} nueva.
     *
     * @param numPlayers cantidad de jugadores (de 2 a 5)
     * @return la mesa creada
     * @throws IllegalArgumentException si la cantidad de jugadores está fuera de 2 a 5
     */
    public Table createTable(int numPlayers) {
        Deck deck = createStandardDeck();
        return new Table(deck, numPlayers);
    }
}
