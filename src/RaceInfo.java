import java.util.ArrayList;
import java.util.List;

/**
 * Información fija de la carrera (se entrega una vez en init).
 * Las fórmulas de tiempo y combustible son EXACTAMENTE las que usa el motor.
 */
public final class RaceInfo {
    public static final double[] SPEED = {20, 10, 6, 4.5};
    public static final double[] FUEL_MUL = {0.9, 1.0, 1.25, 1.5};

    public final int nodeCount;
    public final double[] x, y, z;      // posición y altitud de cada nodo
    public final Edge[] edges;
    public final List<List<Edge>> adj;  // vías que salen de cada nodo
    public final int[] stations;        // nodos con estación de combustible
    public final boolean[] isStation;
    public final int[] checkpoints;     // 10 checkpoints, en orden obligatorio
    public final int[] cargo;           // carga (kg) que queda tras llegar al checkpoint i
    public final int start, startLoad;
    public final double tankCapacity;
    public final int boosts;
    public final double refuelTime, overweightPenalty, invalidPenalty, maxTime;

    public RaceInfo(double[] x, double[] y, double[] z, Edge[] edges, int[] stations, int[] checkpoints,
                    int[] cargo, int start, int startLoad, double tankCapacity, int boosts, double refuelTime,
                    double overweightPenalty, double invalidPenalty, double maxTime) {
        this.nodeCount = x.length; this.x = x; this.y = y; this.z = z; this.edges = edges;
        this.stations = stations; this.checkpoints = checkpoints; this.cargo = cargo;
        this.start = start; this.startLoad = startLoad; this.tankCapacity = tankCapacity; this.boosts = boosts;
        this.refuelTime = refuelTime; this.overweightPenalty = overweightPenalty;
        this.invalidPenalty = invalidPenalty; this.maxTime = maxTime;
        adj = new ArrayList<>(nodeCount);
        for (int i = 0; i < nodeCount; i++) adj.add(new ArrayList<>());
        for (Edge e : edges) { adj.get(e.a).add(e); adj.get(e.b).add(e); }
        isStation = new boolean[nodeCount];
        for (int s : stations) isStation[s] = true;
    }

    /** Pendiente de subida al recorrer e saliendo de `from`. */
    public double uphill(Edge e, int from) {
        int to = e.other(from);
        return Math.max(0, z[to] - z[from]) / e.dist;
    }

    /** Tiempo de recorrer e desde `from` con carga `load`, sin tráfico ni boost. */
    public double baseTime(Edge e, int from, int load) {
        return (e.dist / SPEED[e.type]) * (1 + load / 8000.0) * (1 + 3 * uphill(e, from));
    }

    /** Combustible que consume recorrer e desde `from` con carga `load`. */
    public double fuelCost(Edge e, int from, int load) {
        return e.dist * FUEL_MUL[e.type] * (1 + load / 6000.0) * (1 + 2 * uphill(e, from));
    }
}
