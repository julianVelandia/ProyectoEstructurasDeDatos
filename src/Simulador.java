import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Simulador local: corre tu Bot sobre un mapa de práctica con las MISMAS reglas que el juez.
 *
 *   javac -encoding UTF-8 -d out src/*.java
 *   java -cp out Simulador                      (todos los mapas de la carpeta mapas/)
 *   java -cp out Simulador mapas/practica-1.txt
 *   java -cp out Simulador mapas/practica-1.txt --traza   (muestra cada decisión)
 *
 * Diferencias con el juez: aquí tu bot corre en el mismo proceso (sin Docker) y los tiempos
 * en ms dependen de tu computador. El juez usa 1 CPU y corta cada decisión a los 200 ms.
 * No necesitas modificar este archivo y no se envía.
 */
public final class Simulador {
    static final double INVALID_WAIT = 2, WAIT_TIME = 1;
    static final int MAX_DECISIONS = 2500, MAX_TIMEOUTS = 30;
    static final long DECISION_MS = 200, INIT_MS = 8000;

    /** Evento programado del mapa: afecta varias vías entre t y until. */
    static final class Programado {
        int type; double t, until, factor; int value; int[] edges;
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.ROOT); // números con punto decimal, como en la pantalla
        boolean traza = Arrays.asList(args).contains("--traza");
        List<Path> mapas = new ArrayList<>();
        for (String a : args) if (!a.startsWith("--")) mapas.add(Paths.get(a));
        if (mapas.isEmpty()) {
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(Paths.get("mapas"), "*.txt")) {
                for (Path p : ds) mapas.add(p);
            }
            Collections.sort(mapas);
        }
        if (mapas.isEmpty()) { System.out.println("No hay mapas. Uso: java -cp out Simulador mapas/practica-1.txt"); return; }
        double total = 0;
        boolean todos = true;
        for (Path p : mapas) {
            Resultado r = correr(p, traza);
            System.out.println(r);
            total += r.puntaje;
            todos &= r.estado.equals("ok");
        }
        if (mapas.size() > 1) System.out.println(todos ? String.format("%nSuma de puntajes: %.2f", total)
                : "\nAlgún mapa no se completó: en la competencia, quien no termina queda detrás de todos los que sí terminan.");
    }

    static final class Resultado {
        String mapa, estado = "ok", error;
        double tiempo, penal, puntaje;
        int cp, k, decisiones, timeouts;
        double msProm, msMax;
        double[] llegada;

        @Override public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("%n== %s ==%n", mapa));
            sb.append(String.format("Estado: %s%n", ESTADOS.getOrDefault(estado, estado)));
            if (error != null) sb.append("Error:\n").append(error).append('\n');
            sb.append(String.format("Checkpoints: %d/%d   Tiempo: %.2f s   Penalizaciones: %.0f   PUNTAJE: %.2f%n", cp, k, tiempo, penal, puntaje));
            sb.append(String.format("Decisiones: %d   Timeouts: %d   ms por decisión: prom %.2f, máx %.1f%n", decisiones, timeouts, msProm, msMax));
            if (llegada != null) {
                sb.append("Llegada a cada checkpoint (s):");
                for (int i = 0; i < cp; i++) sb.append(String.format(" %d:%.1f", i + 1, llegada[i]));
                sb.append('\n');
            }
            return sb.toString();
        }
    }

    static final Map<String, String> ESTADOS = Map.of(
            "ok", "completó la carrera",
            "sinCombustible", "se quedó sin combustible",
            "tiempoMax", "superó el tiempo máximo de carrera",
            "maxDecisiones", "superó el máximo de decisiones (" + MAX_DECISIONS + ")",
            "timeouts", "demasiados timeouts (más de " + MAX_TIMEOUTS + ")",
            "error", "el bot lanzó una excepción");

    static Resultado correr(Path archivo, boolean traza) throws IOException {
        BufferedReader in = Files.newBufferedReader(archivo, StandardCharsets.UTF_8);
        String line = in.readLine();
        while (line != null && line.startsWith("#")) line = in.readLine();
        int[] nm = ints(line);
        int n = nm[0], m = nm[1];
        double[] x = new double[n], y = new double[n], z = new double[n];
        for (int i = 0; i < n; i++) {
            String[] p = in.readLine().split(" ");
            x[i] = Double.parseDouble(p[0]); y[i] = Double.parseDouble(p[1]); z[i] = Double.parseDouble(p[2]);
        }
        Edge[] edges = new Edge[m];
        for (int i = 0; i < m; i++) {
            String[] p = in.readLine().split(" ");
            edges[i] = new Edge(i, Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                    Double.parseDouble(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]));
        }
        int[] stations = ints(in.readLine()), checkpoints = ints(in.readLine()), cargo = ints(in.readLine()), sl = ints(in.readLine());
        String[] pr = in.readLine().split(" ");
        double tank = Double.parseDouble(pr[0]), refuelTime = Double.parseDouble(pr[2]);
        double overweight = Double.parseDouble(pr[3]), invalid = Double.parseDouble(pr[4]), maxTime = Double.parseDouble(pr[5]);
        int boostsIni = Integer.parseInt(pr[1]);
        int ne = Integer.parseInt(in.readLine().split(" ")[1]);
        Programado[] eventos = new Programado[ne];
        for (int i = 0; i < ne; i++) {
            String[] p = in.readLine().split(" ");
            Programado ev = new Programado();
            ev.type = Integer.parseInt(p[0]); ev.t = Double.parseDouble(p[1]); ev.until = Double.parseDouble(p[2]);
            ev.factor = Double.parseDouble(p[3]); ev.value = Integer.parseInt(p[4]);
            ev.edges = new int[p.length - 5];
            for (int j = 5; j < p.length; j++) ev.edges[j - 5] = Integer.parseInt(p[j]);
            eventos[i] = ev;
        }
        RaceInfo info = new RaceInfo(x, y, z, edges, stations, checkpoints, cargo, sl[0], sl[1],
                tank, boostsIni, refuelTime, overweight, invalid, maxTime);
        boolean[] isStation = info.isStation;

        Resultado r = new Resultado();
        r.mapa = archivo.getFileName().toString();
        r.k = checkpoints.length;
        r.llegada = new double[r.k];

        double t = 0, fuel = tank, penalty = 0;
        int node = sl[0], load = sl[1], boosts = boostsIni, cp = 0;
        double totalMs = 0;

        Bot bot;
        try {
            long t0 = System.nanoTime();
            bot = new Bot();
            bot.init(info);
            double ms = (System.nanoTime() - t0) / 1e6;
            if (ms > INIT_MS) System.out.printf("AVISO: init() tardó %.0f ms; el juez permite %d ms (incluida la compilación).%n", ms, INIT_MS);
        } catch (Throwable e) {
            r.estado = "error"; r.error = stack(e);
            return r;
        }

        String estado = "ok";
        while (cp < r.k) {
            if (t >= maxTime) { estado = "tiempoMax"; break; }
            if (r.decisiones >= MAX_DECISIONS) { estado = "maxDecisiones"; break; }
            r.decisiones++;

            // eventos activos en t (mismo orden que el juez)
            List<Event> activos = new ArrayList<>();
            for (Programado ev : eventos) {
                if (ev.t > t) break;
                if (t >= ev.until) continue;
                for (int e : ev.edges) activos.add(new Event(ev.type, e, ev.factor, ev.until, ev.value));
            }
            HashSet<Integer> cerradas = new HashSet<>();
            HashMap<Integer, Double> trafico = new HashMap<>();
            HashMap<Integer, Integer> peajes = new HashMap<>();
            for (Event a : activos) {
                if (a.type == Event.CIERRE) cerradas.add(a.edge);
                else if (a.type == Event.TRANCON) trafico.put(a.edge, Math.max(trafico.getOrDefault(a.edge, 1.0), a.factor));
                else peajes.put(a.edge, a.value);
            }

            RaceState s = new RaceState(t, node, fuel, load, boosts, cp, penalty, Collections.unmodifiableList(activos));
            Action a;
            long t0 = System.nanoTime();
            try {
                a = bot.next(s);
            } catch (Throwable e) {
                estado = "error"; r.error = stack(e);
                break;
            }
            double ms = (System.nanoTime() - t0) / 1e6;
            totalMs += ms; r.msMax = Math.max(r.msMax, ms);
            if (ms > DECISION_MS) {
                r.timeouts++;
                if (traza) System.out.printf("  t=%8.2f  TIMEOUT (%.0f ms): se pierde 1 s%n", t, ms);
                t += WAIT_TIME;
                if (r.timeouts > MAX_TIMEOUTS) { estado = "timeouts"; break; }
                continue;
            }
            if (a == null) a = Action.waitOneSecond();

            if (a.refuel) {
                if (isStation[node]) { t += refuelTime; fuel = tank; if (traza) System.out.printf("  t=%8.2f  recarga en %d%n", t, node); }
                else { penalty += invalid; t += INVALID_WAIT; if (traza) System.out.printf("  t=%8.2f  INVÁLIDA: no hay estación en %d (+%.0f)%n", t, node, invalid); }
            }
            if (a.edge < 0) {
                if (!a.refuel) t += WAIT_TIME;
                continue;
            }
            Edge e = a.edge < m ? edges[a.edge] : null;
            if (e == null || (e.a != node && e.b != node) || cerradas.contains(e.id)) {
                penalty += invalid; t += INVALID_WAIT;
                if (traza) System.out.printf("  t=%8.2f  INVÁLIDA: vía %d %s (+%.0f)%n", t, a.edge,
                        e == null || (e.a != node && e.b != node) ? "no sale de este nodo" : "cerrada", invalid);
                continue;
            }
            int to = e.a == node ? e.b : e.a;
            double time = info.baseTime(e, node, load) * trafico.getOrDefault(e.id, 1.0);
            boolean boost = a.boost && boosts > 0;
            if (boost) { time *= 0.5; boosts--; }
            double gasto = info.fuelCost(e, node, load);
            if (gasto > fuel + 1e-9) {
                t += time * (fuel / gasto); fuel = 0;
                estado = "sinCombustible";
                if (traza) System.out.printf("  t=%8.2f  SIN COMBUSTIBLE en la vía %d%n", t, e.id);
                break;
            }
            t += time;
            fuel -= gasto;
            node = to;
            int toll = peajes.containsKey(e.id) ? peajes.get(e.id) : e.toll;
            if (toll > 0) penalty += toll;
            boolean multa = e.maxWeight > 0 && load > e.maxWeight;
            if (multa) penalty += overweight;
            if (traza) System.out.printf("  t=%8.2f  vía %5d -> nodo %5d%s%s%s  comb=%.0f%n", t, e.id, to,
                    boost ? "  BOOST" : "", toll > 0 ? "  peaje +" + toll : "", multa ? "  MULTA PESO +" + (int) overweight : "", fuel);
            if (node == checkpoints[cp]) {
                load = cargo[cp];
                r.llegada[cp] = t;
                cp++;
                if (traza) System.out.printf("  t=%8.2f  *** CHECKPOINT %d *** carga ahora %d kg%n", t, cp, load);
            }
        }
        r.estado = estado;
        r.cp = cp;
        r.tiempo = round2(t);
        r.penal = penalty;
        r.puntaje = round2(r.tiempo + penalty);
        r.msProm = r.decisiones > 0 ? totalMs / r.decisiones : 0;
        return r;
    }

    static double round2(double v) { return new java.math.BigDecimal(v).setScale(2, java.math.RoundingMode.HALF_UP).doubleValue(); }

    static int[] ints(String line) {
        String s = line.trim();
        if (s.isEmpty()) return new int[0];
        String[] p = s.split(" ");
        int[] r = new int[p.length];
        for (int i = 0; i < p.length; i++) r[i] = Integer.parseInt(p[i]);
        return r;
    }

    static String stack(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
