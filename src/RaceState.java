import java.util.List;

/** Estado del vehículo y eventos activos en el momento de decidir. */
public final class RaceState {
    /** Tiempo de carrera transcurrido (s). */
    public final double time;
    /** Nodo donde está el vehículo. */
    public final int node;
    public final double fuel;
    /** Carga actual en kg. */
    public final int load;
    public final int boostsLeft;
    /** Índice del próximo checkpoint (0..9). */
    public final int nextCheckpoint;
    /** Penalizaciones acumuladas. */
    public final double penalty;
    /** Eventos activos ahora mismo (cierres, trancones, peajes cambiados). */
    public final List<Event> events;

    private final java.util.HashSet<Integer> closed = new java.util.HashSet<>();
    private final java.util.HashMap<Integer, Double> traffic = new java.util.HashMap<>();
    private final java.util.HashMap<Integer, Integer> tolls = new java.util.HashMap<>();

    public RaceState(double time, int node, double fuel, int load, int boostsLeft, int nextCheckpoint,
                     double penalty, List<Event> events) {
        this.time = time; this.node = node; this.fuel = fuel; this.load = load; this.boostsLeft = boostsLeft;
        this.nextCheckpoint = nextCheckpoint; this.penalty = penalty; this.events = events;
        for (Event e : events) {
            if (e.type == Event.CIERRE) closed.add(e.edge);
            else if (e.type == Event.TRANCON) traffic.merge(e.edge, e.factor, Math::max);
            else tolls.put(e.edge, e.value);
        }
    }

    public boolean isClosed(int edgeId) { return closed.contains(edgeId); }
    /** Multiplicador de tráfico actual de la vía (1.0 si no hay trancón). */
    public double trafficFactor(int edgeId) { return traffic.getOrDefault(edgeId, 1.0); }
    /** Peaje vigente de la vía (considera cambios por eventos). */
    public int currentToll(Edge e) { return tolls.getOrDefault(e.id, e.toll); }
}
