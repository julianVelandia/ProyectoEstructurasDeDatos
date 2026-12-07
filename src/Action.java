/** Decisión del bot en una intersección. */
public final class Action {
    /** Id de la vía a tomar, o -1 para esperar 1 segundo. */
    public final int edge;
    /** Usar un boost en esta vía (reduce su tiempo a la mitad). */
    public final boolean boost;
    /** Recargar combustible antes de moverse (solo en estaciones; cuesta tiempo). */
    public final boolean refuel;

    private Action(int edge, boolean boost, boolean refuel) {
        this.edge = edge; this.boost = boost; this.refuel = refuel;
    }

    public static Action move(Edge e) { return new Action(e.id, false, false); }
    public static Action move(int edgeId) { return new Action(edgeId, false, false); }
    public static Action waitOneSecond() { return new Action(-1, false, false); }

    public Action withBoost() { return new Action(edge, true, refuel); }
    public Action withRefuel() { return new Action(edge, boost, true); }
}
