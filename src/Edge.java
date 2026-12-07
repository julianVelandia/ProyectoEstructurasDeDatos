/** Una vía (arista no dirigida) del mapa. */
public final class Edge {
    public static final int AUTOPISTA = 0, CARRETERA = 1, TROCHA = 2, MONTANA = 3;

    public final int id, a, b, type;
    /** Longitud de la vía. */
    public final double dist;
    /** Peso máximo permitido en kg (0 = sin límite). Excederlo cuesta una multa. */
    public final int maxWeight;
    /** Peaje base (penalización). Puede cambiar con eventos de tipo PEAJE. */
    public final int toll;

    public Edge(int id, int a, int b, int type, double dist, int maxWeight, int toll) {
        this.id = id; this.a = a; this.b = b; this.type = type;
        this.dist = dist; this.maxWeight = maxWeight; this.toll = toll;
    }

    /** El otro extremo de la vía. */
    public int other(int node) { return node == a ? b : a; }
}
