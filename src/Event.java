/** Evento dinámico activo sobre una vía. */
public final class Event {
    public static final int CIERRE = 0, TRANCON = 1, PEAJE = 2;

    public final int type, edge;
    /** Para TRANCON: multiplicador del tiempo de la vía (p. ej. 3.5). */
    public final double factor;
    /** Instante (s de carrera) en que termina el evento. */
    public final double until;
    /** Para PEAJE: nuevo valor del peaje. */
    public final int value;

    public Event(int type, int edge, double factor, double until, int value) {
        this.type = type; this.edge = edge; this.factor = factor; this.until = until; this.value = value;
    }
}
