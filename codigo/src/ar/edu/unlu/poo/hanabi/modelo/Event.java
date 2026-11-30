package ar.edu.unlu.poo.hanabi.modelo;

/**
 * Eventos que el modelo ({@code Table}) comunica a sus observadores (el {@code Controller}).
 *
 * <p>Es la "señal" del patrón Observer: cuando algo importante pasa en el modelo, se llama a
 * {@code notify(evento)} y cada observador decide qué hacer según el tipo de evento.</p>
 */
public enum Event {
    /** Se registró el último jugador, se repartieron las cartas y la partida comienza. */
    INIT,

    /** Un jugador jugó una carta que NO encajaba en su castillo: suma un rayo de tormenta. */
    MISTAKE,

    /** La partida terminó (ver {@link EndGame} para saber el motivo). */
    GAME_OVER,

    /** Un jugador jugó una carta correctamente y quedó colocada en su castillo. */
    PLAYER_PLAY,

    /** Un jugador le dio una pista (de color o de número) a un compañero. */
    CLUE_GIVEN,

    /** Un jugador descartó una carta y recuperó una ficha de pista. */
    CARD_DISCARDED,

    /** Un jugador reordenó las cartas de su mano (no consume el turno). */
    HAND_REORDERED
}
