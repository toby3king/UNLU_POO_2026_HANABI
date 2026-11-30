package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

/**
 * Un jugador de la partida: tiene nombre, edad, un identificador único y una mano de cartas.
 *
 * <p>Implementa {@link IPlayer} (la vista pública que ven el controlador y la vista). Los
 * métodos que modifican la mano ({@code giveCard}, {@code removeCardAt}, etc.) solo los usa
 * el modelo, ya que el resto del sistema solo conoce {@code IPlayer}.</p>
 */
public class Player implements IPlayer {
    /**
     * Contador compartido por TODOS los jugadores (por eso es {@code static}) que entrega el
     * próximo id disponible. Arranca en 1 y se incrementa cada vez que se crea un jugador,
     * así que no hay dos jugadores con el mismo id.
     */
    private static int ID = 1;

    /** Identificador único de este jugador. Se usa en {@link #equals(Object)} y {@link #hashCode()}. */
    private final int playerId;

    /** Mano de cartas del jugador (con su límite máximo de cartas). */
    private final PlayerHand hand;

    /** Nombre del jugador, tal como se muestra en pantalla. */
    private final String name;

    /** Edad del jugador; el de mayor edad empieza la partida. */
    private final int age;

    /**
     * Crea un jugador con la mano vacía y le asigna automáticamente un id único.
     *
     * @param age         edad del jugador
     * @param name        nombre del jugador
     * @param maxHandSize cantidad máxima de cartas que puede tener en la mano
     *                    (5 si son 2 o 3 jugadores, 4 si son 4 o 5)
     */
    public Player(int age, String name, int maxHandSize) {
        this.playerId = ID++;
        this.hand = new PlayerHand(maxHandSize);
        this.name = name;
        this.age = age;
    }

    /**
     * Agrega una carta a la mano del jugador (por ejemplo al repartir o al robar).
     *
     * @param card carta a agregar
     * @return {@code true} si se agregó; {@code false} si la mano ya está llena o la carta es {@code null}
     */
    public boolean giveCard(Card card) {
        return hand.putCard(card);
    }

    /**
     * Quita de la mano una carta concreta (comparando por referencia primero).
     *
     * @param card carta a quitar
     * @return {@code true} si la carta estaba en la mano y se quitó
     */
    public boolean removeCard(Card card) {
        return hand.takeCard(card);
    }

    /**
     * Quita y devuelve la carta que está en la posición indicada de la mano.
     * Es lo que se usa al jugar o descartar una carta.
     *
     * @param index posición de la carta, empezando en 0
     * @return la carta quitada, o {@code null} si la posición no es válida
     */
    public Card removeCardAt(int index) {
        return hand.takeCardAt(index);
    }

    /**
     * Mira (sin quitar) la carta en la posición indicada.
     *
     * @param index posición de la carta, empezando en 0
     * @return la carta, o {@code null} si la posición no es válida
     */
    public Card getCardAt(int index) {
        if (index < 0 || index >= hand.size()) return null;
        return hand.viewCard(index);
    }

    /**
     * Mueve una carta de una posición a otra dentro de la mano (reordenar).
     *
     * @param fromIndex posición actual de la carta, empezando en 0
     * @param toIndex   nueva posición, empezando en 0
     * @return {@code true} si se pudo mover; {@code false} si alguna posición no es válida
     */
    public boolean moveCard(int fromIndex, int toIndex) {
        return hand.moveCard(fromIndex, toIndex);
    }

    /**
     * Indica si el jugador tiene en la mano una carta igual a la dada (mismo color y número).
     *
     * @param card carta a buscar
     * @return {@code true} si hay una carta igual en la mano; {@code false} si no hay o si el
     *         parámetro no es una {@link Card}
     */
    public boolean inHand(ICard card) {
        if (!(card instanceof Card concreteCard)) return false;
        for (int i = 0; i < hand.size(); i++) {
            if (hand.viewCard(i).equals(concreteCard)) return true;
        }
        return false;
    }

    /**
     * Cantidad de cartas que tiene el jugador en este momento.
     *
     * @return número de cartas en la mano
     */
    public int remainingCards() {
        return hand.size();
    }

    /**
     * Devuelve las cartas de la mano en orden.
     *
     * @return lista no modificable con las cartas de la mano
     */
    public List<Card> getHand() {
        return hand.getHand();
    }

    /** {@inheritDoc} */
    @Override
    public String getName() {
        return name;
    }

    /** {@inheritDoc} */
    @Override
    public int getId() {
        return playerId;
    }

    /** {@inheritDoc} */
    @Override
    public int getAge() {
        return age;
    }

    /**
     * Dos jugadores son iguales si tienen el mismo id (no importa si comparten nombre o edad).
     *
     * @param obj objeto a comparar
     * @return {@code true} si es un {@link IPlayer} con el mismo id
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof IPlayer other)) return false;
        return playerId == other.getId();
    }

    /**
     * Código hash coherente con {@link #equals(Object)}: se calcula solo con el id.
     *
     * @return el código hash del jugador
     */
    @Override
    public int hashCode() {
        return Integer.hashCode(playerId);
    }
}
