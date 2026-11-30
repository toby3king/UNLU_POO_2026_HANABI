package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TurnAndPlayerManager {
    private final int maxPlayers;
    private final List<Player> players;
    private Player playerInTurn;

    public TurnAndPlayerManager(int maxPlayers) {
        this.maxPlayers = maxPlayers;
        this.players = new ArrayList<>();
    }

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

    public Player playerInTurn() {
        if (playerInTurn == null && isAllPlayerConnected()) {
            selectStartingPlayer();
        }
        return playerInTurn;
    }

    public boolean addPlayer(Player player) {
        if (player == null || players.size() >= maxPlayers || players.contains(player)) {
            return false;
        }
        players.add(player);
        return true;
    }

    public boolean isAllPlayerConnected() {
        return players.size() == maxPlayers;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public boolean isCurrentPlayer(Player candidate) {
        return playerInTurn != null && playerInTurn.equals(candidate);
    }

    public void advanceTurn() {
        if (players.isEmpty() || playerInTurn == null) return;
        int current = players.indexOf(playerInTurn);
        playerInTurn = players.get((current + 1) % players.size());
    }
}
