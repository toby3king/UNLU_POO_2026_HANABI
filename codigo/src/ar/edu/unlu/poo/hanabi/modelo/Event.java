package ar.edu.unlu.poo.hanabi.modelo;

/** Eventos que el modelo puede comunicar a sus observadores. */
public enum Event {
    INIT,
    MISTAKE,
    GAME_OVER,
    PLAYER_PLAY,
    CLUE_GIVEN,
    CARD_DISCARDED,
    HAND_REORDERED
}
