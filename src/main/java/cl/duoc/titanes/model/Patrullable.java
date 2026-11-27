package cl.duoc.titanes.model;

/**
 * Comportamiento de los titanes que pueden ser asignados a rondas de patrullaje en Jump City.
 */
public interface Patrullable {

    /** @return true si el titán está disponible para patrullar. */
    boolean isDisponiblePatrulla();

    /** @param disponiblePatrulla true si queda disponible para patrullaje. */
    void setDisponiblePatrulla(boolean disponiblePatrulla);
}
