package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Administra la lista de jugadores y de quién es el turno.
 *
 * <p>Los jugadores se guardan en el orden en que se registraron, y el turno rota en ese
 * orden: después del último jugador vuelve el primero.</p>
 */
public class TurnAndPlayerManager {
    /** Cantidad de jugadores con la que se completa la mesa (entre 2 y 5). */
    private final int maxPlayers;

    /** Jugadores registrados, en orden de registro (es también el orden de turnos). */
    private final List<Player> players;

    /** Jugador al que le toca jugar ahora. Es {@code null} hasta que empieza la partida. */
    private Player playerInTurn;

    /**
     * Crea el gestor sin jugadores todavía.
     *
     * @param maxPlayers cantidad de jugadores que tendrá la partida
     */
    public TurnAndPlayerManager(int maxPlayers) {
        this.maxPlayers = maxPlayers;
        this.players = new ArrayList<>();
    }

    /**
     * Elige quién empieza: el jugador de mayor edad. Si hay empate, queda el primero que se
     * registró entre los de mayor edad. No hace nada si todavía no hay jugadores.
     */
    public void selectStartingPlayer() {
        if (players.isEmpty()) return;
        Player oldest = players.get(0);
        for (Player p : players) {
            if (p.getAge() > oldest.getAge()) {
                oldest = p;
            }
        }
        this.playerInTurn = oldest;
    }

    /**
     * Devuelve el jugador al que le toca. Si la mesa ya está completa pero todavía no se había
     * elegido quién empieza, lo elige en ese momento.
     *
     * @return el jugador en turno, o {@code null} si la partida todavía no puede empezar
     */
    public Player playerInTurn() {
        if (playerInTurn == null && isAllPlayerConnected()) {
            selectStartingPlayer();
        }
        return playerInTurn;
    }

    /**
     * Registra un jugador nuevo.
     *
     * @param player jugador a agregar
     * @return {@code true} si se agregó; {@code false} si es {@code null}, si la mesa ya está
     *         completa o si ya estaba registrado
     */
    public boolean addPlayer(Player player) {
        if (player == null || players.size() >= maxPlayers || players.contains(player)) {
            return false;
        }
        players.add(player);
        return true;
    }

    /**
     * Indica si ya se registraron todos los jugadores esperados.
     *
     * @return {@code true} si la cantidad de jugadores llegó a {@code maxPlayers}
     */
    public boolean isAllPlayerConnected() {
        return players.size() == maxPlayers;
    }

    /**
     * Devuelve la cantidad de jugadores con la que se completa la mesa.
     *
     * @return cantidad de jugadores de la partida (entre 2 y 5)
     */
    public int getMaxPlayers() {
        return maxPlayers;
    }

    /**
     * Devuelve los jugadores en orden de turno.
     *
     * @return lista no modificable de jugadores
     */
    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    /**
     * Indica si el jugador dado es el que está en turno.
     *
     * @param candidate jugador a consultar
     * @return {@code true} si es el jugador en turno
     */
    public boolean isCurrentPlayer(Player candidate) {
        return playerInTurn != null && playerInTurn.equals(candidate);
    }

    /**
     * Pasa el turno al siguiente jugador de la lista; después del último vuelve al primero
     * (el {@code %} hace que la posición "dé la vuelta"). No hace nada si no hay jugadores
     * o la partida no empezó.
     */
    public void advanceTurn() {
        if (players.isEmpty() || playerInTurn == null) return;
        int current = players.indexOf(playerInTurn);
        playerInTurn = players.get((current + 1) % players.size());
    }
}
