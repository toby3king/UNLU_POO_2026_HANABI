package ar.edu.unlu.poo.hanabi.modelo;

import ar.edu.unlu.poo.hanabi.common.IObservable;
import ar.edu.unlu.poo.hanabi.common.IObserver;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * La mesa de juego: es la <b>fachada del modelo</b> y la clase central de las reglas de Hanabi.
 *
 * <p>Coordina todos los elementos de la partida (mazo, descartes, castillos, jugadores/turnos y
 * rayos/pistas) y es lo único con lo que habla el controlador. Cada acción de un jugador
 * (jugar, descartar, dar pista, reordenar) sigue el mismo esquema:</p>
 * <ol>
 *   <li>Validar que la acción se pueda hacer ({@link #canAct(IPlayer)} y reglas propias).</li>
 *   <li>Aplicar la regla y actualizar el estado.</li>
 *   <li>Avanzar el turno (salvo que la partida haya terminado).</li>
 *   <li>Notificar un {@link Event} a los observadores.</li>
 * </ol>
 *
 * <p>Implementa {@link IObservable}: el controlador se suscribe y se entera de lo que ocurre
 * mediante los eventos, sin que el modelo conozca nada de la vista.</p>
 */
public class Table implements IObservable {
    /** Mazo de robo: de acá se reparte y se repone la carta tras jugar o descartar. */
    private final Deck gameDeck;

    /** Pila de descartes: recibe las cartas descartadas y las jugadas por error. */
    private final DiscardStack gameDiscard;

    /** Gestor de la lista de jugadores y del turno actual. */
    private final TurnAndPlayerManager players;

    /** Gestor de los rayos de tormenta (errores) y de las fichas de pista. */
    private final MisstakeAndClueManager missAndCl;

    /** Los 5 castillos, uno por color, para encontrar rápido el castillo de la carta jugada. */
    private final Map<Color, FwCastleCardStack> fwCastles;

    /** Observadores suscriptos (en este proyecto, el {@code Controller}) a los que se les avisa cada evento. */
    private final List<IObserver> observers;

    /** Cantidad de cartas por jugador: 5 si son 2 o 3 jugadores, 4 si son 4 o 5. */
    private final int cardsPerPlayer;

    /** {@code true} cuando la partida ya comenzó (todos los jugadores registrados y cartas repartidas). */
    private boolean init = false;

    /** {@code true} cuando el mazo se vació y se está jugando la última ronda (ya no se roba). */
    private boolean lastRound = false;

    /**
     * Cuenta regresiva de turnos que faltan en la última ronda. Al vaciarse el mazo se carga con
     * (cantidad de jugadores + 1) y se descuenta 1 al terminar cada turno; el descuento del propio
     * turno en que se robó la última carta hace que queden exactamente tantos turnos como
     * jugadores. Al llegar a 0 termina la partida.
     */
    private int finalTurnsRemaining = 0;

    /** Motivo por el que terminó la partida; es {@code null} mientras la partida sigue. */
    private EndGame endReason = null;

    /**
     * Última carta jugada o descartada. La usa el controlador para armar el mensaje de resultado
     * ("Jugaste [Rojo 3]..."). Vale {@code null} después de dar una pista.
     */
    private Card lastResolvedCard = null;

    /** Texto que resume la última pista dada (quién se la dio a quién y qué indicó). Vacío si la última acción no fue una pista. */
    private String lastClueSummary = "";

    /**
     * Crea la mesa con un mazo ya armado. Todavía no tiene jugadores: la partida comienza
     * cuando se registra el último.
     *
     * @param deck       mazo con el que se jugará
     * @param maxPlayers cantidad de jugadores (de 2 a 5)
     * @throws IllegalArgumentException si la cantidad de jugadores no está entre 2 y 5
     */
    public Table(Deck deck, int maxPlayers) {
        if (maxPlayers < 2 || maxPlayers > 5) {
            throw new IllegalArgumentException("Hanabi admite entre 2 y 5 jugadores.");
        }
        this.gameDeck = deck;
        this.gameDiscard = new DiscardStack();
        this.players = new TurnAndPlayerManager(maxPlayers);
        this.missAndCl = new MisstakeAndClueManager();
        this.cardsPerPlayer = (maxPlayers <= 3) ? 5 : 4;
        this.fwCastles = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            fwCastles.put(color, new FwCastleCardStack(color));
        }
        this.observers = new ArrayList<>();
    }

    // =====================================================================
    // ACCIONES DEL JUGADOR
    // =====================================================================

    /**
     * Juega una carta de la mano del jugador en turno.
     *
     * <ul>
     *   <li>Si la carta encaja en su castillo: se coloca. Si con eso el castillo llega a 5,
     *       se recupera una ficha de pista. Se notifica {@link Event#PLAYER_PLAY}.</li>
     *   <li>Si no encaja: va a los descartes y se suma un rayo. Se notifica {@link Event#MISTAKE}.</li>
     * </ul>
     * En ambos casos el jugador roba una carta de reemplazo, se evalúa si terminó la partida
     * y, si sigue, pasa el turno. Si la partida terminó, además se notifica {@link Event#GAME_OVER}.
     *
     * @param player    jugador que juega (debe ser el que está en turno)
     * @param cardIndex posición de la carta en su mano, empezando en 0
     * @return {@code true} si se realizó la jugada; {@code false} si no era su turno o la posición no es válida
     */
    public boolean playCard(IPlayer player, int cardIndex) {
        if (!canAct(player)) return false;
        Player concretePlayer = (Player) player;
        Card concreteCard = concretePlayer.removeCardAt(cardIndex);
        if (concreteCard == null) return false;

        this.lastResolvedCard = concreteCard;
        this.lastClueSummary = "";

        FwCastleCardStack castle = fwCastles.get(concreteCard.getFwColor());
        boolean played = castle.playCard(concreteCard);

        if (played) {
            if (castle.isFull()) {
                missAndCl.addClue();
            }
            drawReplacementCard(concretePlayer);
            updateEndStateAfterTurn();
            if (!isGameOver()) {
                players.advanceTurn();
            }
            notify(Event.PLAYER_PLAY);
            if (isGameOver()) {
                notify(Event.GAME_OVER);
            }
        } else {
            gameDiscard.discard(concreteCard);
            missAndCl.addMisstake();
            drawReplacementCard(concretePlayer);
            updateEndStateAfterTurn();
            if (!isGameOver()) {
                players.advanceTurn();
            }
            notify(Event.MISTAKE);
            if (isGameOver()) {
                notify(Event.GAME_OVER);
            }
        }
        return true;
    }

    /**
     * Da una pista de color a un compañero: indica cuáles de sus cartas son de ese color.
     *
     * <p>Las cartas del receptor que coinciden quedan con el color "revelado"; las que no
     * coinciden anotan que no son de ese color. Gasta una ficha de pista, pasa el turno y
     * notifica {@link Event#CLUE_GIVEN}.</p>
     *
     * @param giver    jugador que da la pista (debe ser el que está en turno)
     * @param receiver compañero que recibe la pista (no puede ser el mismo que la da)
     * @param color    color indicado
     * @return {@code true} si se dio la pista; {@code false} si no era su turno, los datos no son
     *         válidos o no quedan fichas de pista
     */
    public boolean giveColorClue(IPlayer giver, IPlayer receiver, Color color) {
        if (!canAct(giver) || receiver == null || giver.equals(receiver) || color == null) {
            return false;
        }
        if (!missAndCl.isAvailableClue()) return false;

        Player target = (Player) receiver;
        int matches = 0;
        for (Card c : target.getHand()) {
            if (c.getFwColor() == color) {
                c.revealColor();
                matches++;
            } else {
                c.eliminateColor(color);
            }
        }
        this.lastResolvedCard = null;
        this.lastClueSummary = matches > 0
                ? giver.getName() + " le indicó a " + target.getName() + " sus cartas de color " + color.getLabel() + " (" + matches + ")."
                : giver.getName() + " le indicó a " + target.getName() + " que NO tiene cartas de color " + color.getLabel() + ".";

        missAndCl.useClue();
        updateEndStateAfterTurn();
        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CLUE_GIVEN);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    /**
     * Da una pista de número a un compañero: indica cuáles de sus cartas tienen ese número.
     * Funciona igual que {@link #giveColorClue(IPlayer, IPlayer, Color)} pero con el número.
     *
     * @param giver    jugador que da la pista (debe ser el que está en turno)
     * @param receiver compañero que recibe la pista (no puede ser el mismo que la da)
     * @param level    número indicado (de 1 a 5)
     * @return {@code true} si se dio la pista; {@code false} si no era su turno, los datos no son
     *         válidos o no quedan fichas de pista
     */
    public boolean giveLevelClue(IPlayer giver, IPlayer receiver, int level) {
        if (!canAct(giver) || receiver == null || giver.equals(receiver) || level < 1 || level > 5) {
            return false;
        }
        if (!missAndCl.isAvailableClue()) return false;

        Player target = (Player) receiver;
        int matches = 0;
        for (Card c : target.getHand()) {
            if (c.getFwLevel() == level) {
                c.revealLevel();
                matches++;
            } else {
                c.eliminateLevel(level);
            }
        }
        this.lastResolvedCard = null;
        this.lastClueSummary = matches > 0
                ? giver.getName() + " le indicó a " + target.getName() + " sus cartas con número " + level + " (" + matches + ")."
                : giver.getName() + " le indicó a " + target.getName() + " que NO tiene cartas con número " + level + ".";

        missAndCl.useClue();
        updateEndStateAfterTurn();
        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CLUE_GIVEN);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    /**
     * Descarta una carta de la mano del jugador en turno y recupera una ficha de pista.
     * El jugador roba una carta de reemplazo y pasa el turno. Notifica {@link Event#CARD_DISCARDED}.
     *
     * @param player    jugador que descarta (debe ser el que está en turno)
     * @param cardIndex posición de la carta en su mano, empezando en 0
     * @return {@code true} si se descartó; {@code false} si no era su turno, la posición no es
     *         válida o ya están las 8 fichas de pista (no hay nada que recuperar)
     */
    public boolean discardCard(IPlayer player, int cardIndex) {
        if (!canAct(player) || missAndCl.isAllUnusedClue()) {
            return false;
        }
        Player concretePlayer = (Player) player;
        Card concreteCard = concretePlayer.removeCardAt(cardIndex);
        if (concreteCard == null) return false;

        this.lastResolvedCard = concreteCard;
        this.lastClueSummary = "";

        gameDiscard.discard(concreteCard);
        missAndCl.addClue();
        drawReplacementCard(concretePlayer);
        updateEndStateAfterTurn();

        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CARD_DISCARDED);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    /**
     * Reordena la mano del jugador en turno moviendo una carta de una posición a otra.
     * <b>No consume el turno</b>: el jugador sigue siendo el mismo. Notifica {@link Event#HAND_REORDERED}.
     *
     * @param player    jugador que reordena (debe ser el que está en turno)
     * @param fromIndex posición actual de la carta, empezando en 0
     * @param toIndex   nueva posición, empezando en 0
     * @return {@code true} si se movió; {@code false} si no era su turno o alguna posición no es válida
     */
    public boolean reorderHand(IPlayer player, int fromIndex, int toIndex) {
        if (!canAct(player)) return false;
        boolean moved = ((Player) player).moveCard(fromIndex, toIndex);
        if (moved) {
            notify(Event.HAND_REORDERED);
        }
        return moved;
    }

    // =====================================================================
    // MÉTODOS INTERNOS (reglas y validaciones)
    // =====================================================================

    /**
     * Comprueba si un jugador puede realizar una acción ahora: la partida tiene que haber
     * empezado, no haber terminado, el jugador no ser {@code null} y ser el que está en turno.
     *
     * @param player jugador que quiere actuar
     * @return {@code true} si puede actuar
     */
    private boolean canAct(IPlayer player) {
        return init && !isGameOver() && player != null && player.equals(players.playerInTurn());
    }

    /**
     * Hace que el jugador robe una carta del mazo para reponer la que usó. Si el mazo queda
     * vacío por primera vez, activa la última ronda: cada jugador tendrá un turno más.
     * Si el mazo ya estaba vacío, no hace nada (la mano se va achicando).
     *
     * @param player jugador que repone su carta
     */
    private void drawReplacementCard(Player player) {
        if (!gameDeck.isEmpty()) {
            Card drawn = gameDeck.dealCard();
            if (drawn != null) {
                player.giveCard(drawn);
            }
            if (gameDeck.isEmpty() && !lastRound) {
                lastRound = true;
                finalTurnsRemaining = players.getPlayers().size() + 1;
            }
        }
    }

    /**
     * Revisa, al terminar un turno, si la partida tiene que terminar y, en ese caso, guarda el
     * motivo. Se evalúa en este orden de prioridad:
     * <ol>
     *   <li>Se llegó al límite de rayos: {@link EndGame#EXCEEDED_MISTAKE_LIMIT}.</li>
     *   <li>Los 5 castillos están completos: {@link EndGame#CASTLE_COMPLETE}.</li>
     *   <li>Es la última ronda y se acabaron los turnos restantes: {@link EndGame#DECK_EMPTY}.</li>
     * </ol>
     */
    private void updateEndStateAfterTurn() {
        if (missAndCl.hasExceededMistakes()) {
            endReason = EndGame.EXCEEDED_MISTAKE_LIMIT;
            return;
        }
        if (areAllCastlesComplete()) {
            endReason = EndGame.CASTLE_COMPLETE;
            return;
        }
        if (lastRound) {
            finalTurnsRemaining--;
            if (finalTurnsRemaining <= 0) {
                endReason = EndGame.DECK_EMPTY;
            }
        }
    }

    /**
     * Indica si los 5 castillos están completos (nivel 5 cada uno).
     *
     * @return {@code true} si todos están llenos
     */
    private boolean areAllCastlesComplete() {
        for (FwCastleCardStack stack : fwCastles.values()) {
            if (!stack.isFull()) return false;
        }
        return true;
    }

    // =====================================================================
    // REGISTRO DE JUGADORES E INICIO DE LA PARTIDA
    // =====================================================================

    /**
     * Registra un jugador nuevo en la mesa. Cuando se registra el último, la partida comienza
     * automáticamente (ver {@link #startGame()}).
     *
     * @param name nombre del jugador
     * @param age  edad del jugador
     * @return el jugador creado, o {@code null} si la mesa ya estaba completa o no se pudo agregar
     */
    public IPlayer addPlayer(String name, int age) {
        if (players.isAllPlayerConnected()) return null;
        Player player = new Player(age, name, cardsPerPlayer);
        if (players.addPlayer(player)) {
            if (players.isAllPlayerConnected()) {
                this.startGame();
            }
            return player;
        }
        return null;
    }

    /**
     * Arranca la partida: marca el juego como iniciado, elige quién empieza (el de mayor edad),
     * reparte las cartas iniciales y notifica {@link Event#INIT}.
     */
    private void startGame() {
        init = true;
        players.selectStartingPlayer();
        gameDeck.dealInitialCards(players.getPlayers(), cardsPerPlayer);
        this.notify(Event.INIT);
    }

    // =====================================================================
    // CONSULTAS (las usa el controlador para que la vista dibuje el estado)
    // =====================================================================

    /**
     * Jugador al que le toca jugar.
     *
     * @return el jugador en turno
     */
    public IPlayer getCurrentPlayer() {
        return players.playerInTurn();
    }

    /**
     * Todos los jugadores, en orden de turno.
     *
     * @return lista no modificable de jugadores
     */
    public List<? extends IPlayer> getPlayers() {
        return players.getPlayers();
    }

    /**
     * Cartas de la mano de un jugador, en solo lectura.
     *
     * @param player jugador consultado
     * @return sus cartas, o una lista vacía si el parámetro no es un jugador del modelo
     */
    public List<? extends ICard> getPlayerCards(IPlayer player) {
        if (!(player instanceof Player concretePlayer)) return List.of();
        return concretePlayer.getHand();
    }

    /**
     * Cartas de la pila de descartes, en orden.
     *
     * @return lista no modificable de cartas descartadas
     */
    public List<? extends ICard> getDiscardedCards() {
        return gameDiscard.getDiscardedCards();
    }

    /**
     * Última carta jugada o descartada (para armar el mensaje de resultado).
     *
     * @return la carta, o {@code null} si la última acción fue una pista
     */
    public ICard getLastResolvedCard() {
        return lastResolvedCard;
    }

    /**
     * Texto resumen de la última pista dada.
     *
     * @return el resumen, o cadena vacía si la última acción no fue una pista
     */
    public String getLastClueSummary() {
        return lastClueSummary;
    }

    /**
     * Cantidad de rayos de tormenta acumulados.
     *
     * @return rayos de 0 a 3
     */
    public int getMisstakes() {
        return missAndCl.getIssues();
    }

    /**
     * Cantidad de cartas que quedan en el mazo.
     *
     * @return cartas restantes
     */
    public int getDeckSize() {
        return gameDeck.size();
    }

    /**
     * Fichas de pista disponibles.
     *
     * @return fichas de 0 a 8
     */
    public int getRemainingClues() {
        return missAndCl.getAvailableClues();
    }

    /**
     * Carta de más arriba (la de mayor número) del castillo de un color.
     *
     * @param color color del castillo
     * @return la carta de la cima, o {@code null} si el castillo está vacío
     */
    public ICard getFwCastle(Color color) {
        FwCastleCardStack stack = fwCastles.get(color);
        if (stack == null || stack.isEmpty()) return null;
        return stack.viewCard(stack.size() - 1);
    }

    /**
     * Nivel actual del castillo de un color.
     *
     * @param color color del castillo
     * @return nivel de 0 a 5 (0 si el color no tiene castillo)
     */
    public int getCastleLevel(Color color) {
        FwCastleCardStack stack = fwCastles.get(color);
        return stack == null ? 0 : stack.getCurrentLevel();
    }

    /**
     * Puntaje de la partida: la suma de los niveles de los 5 castillos (máximo 25).
     * Si la partida terminó por superar el límite de rayos, el puntaje es 0.
     *
     * @return puntaje de 0 a 25
     */
    public int getScore() {
        if (endReason == EndGame.EXCEEDED_MISTAKE_LIMIT) return 0;
        int total = 0;
        for (FwCastleCardStack stack : fwCastles.values()) {
            total += stack.getCurrentLevel();
        }
        return total;
    }

    /**
     * Calificación en texto según el puntaje, como en el reglamento original (de la peor
     * reacción del público a la mejor).
     *
     * @return frase de calificación
     */
    public String getRating() {
        int score = getScore();
        if (score <= 5) return "¡Dios mío! La multitud abucheó a los maestros pirotécnicos.";
        if (score <= 10) return "Pobre! Apenas cosechan algunos aplausos.";
        if (score <= 15) return "OK! Los espectadores han visto mejores espectáculos.";
        if (score <= 20) return "¡Bueno! El público está contento.";
        if (score <= 24) return "¡Muy bien! El público está entusiasmado!";
        return "Legendario! El público nunca olvidará este espectáculo!";
    }

    /**
     * Devuelve la cantidad de jugadores con la que se juega esta partida.
     *
     * @return cantidad de jugadores (de 2 a 5)
     */
    public int getMaxPlayers() {
        return players.getMaxPlayers();
    }

    /**
     * Indica si la partida ya comenzó.
     *
     * @return {@code true} si todos los jugadores están registrados y se repartieron las cartas
     */
    public boolean isGameStarted() {
        return init;
    }

    /**
     * Indica si la partida terminó (hay un motivo de fin guardado).
     *
     * @return {@code true} si terminó
     */
    public boolean isGameOver() {
        return endReason != null;
    }

    /**
     * Indica si se está jugando la última ronda (el mazo ya se vació).
     *
     * @return {@code true} si es la última ronda
     */
    public boolean isLastRound() {
        return lastRound;
    }

    /**
     * Motivo por el que terminó la partida.
     *
     * @return el motivo, o {@code null} si la partida sigue en juego
     */
    public EndGame getEndReason() {
        return endReason;
    }

    // =====================================================================
    // PATRÓN OBSERVER
    // =====================================================================

    /**
     * Suscribe un observador para que reciba los eventos del modelo. Ignora {@code null}
     * y no permite suscribir dos veces el mismo observador.
     *
     * @param observer observador a suscribir
     */
    @Override
    public void addObserver(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /**
     * Avisa un evento a todos los observadores suscriptos. Recorre una copia de la lista para
     * evitar errores si un observador se suscribe o se da de baja mientras se notifica.
     *
     * @param event evento ocurrido
     */
    @Override
    public void notify(Event event) {
        for (IObserver observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}
