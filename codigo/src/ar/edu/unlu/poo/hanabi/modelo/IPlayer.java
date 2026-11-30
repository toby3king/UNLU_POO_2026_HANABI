package ar.edu.unlu.poo.hanabi.modelo;

/**
 * Vista pública mínima de un jugador.
 *
 * <p>El controlador y la vista usan esta interfaz en lugar de {@link Player}, por lo que solo
 * pueden consultar los datos básicos y no tienen acceso a las operaciones internas (como
 * quitar cartas de la mano).</p>
 */
public interface IPlayer {
    /**
     * Identificador único del jugador, asignado automáticamente al crearlo.
     *
     * @return el id del jugador
     */
    int getId();

    /**
     * Edad del jugador. Se usa para decidir quién empieza (el de mayor edad).
     *
     * @return la edad en años
     */
    int getAge();

    /**
     * Nombre del jugador, tal como se muestra en pantalla.
     *
     * @return el nombre
     */
    String getName();
}
