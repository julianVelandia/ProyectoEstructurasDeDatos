import java.util.*;

/*
 * Bot de su equipo
 *
 * Su camión arranca en info.start y debe pasar por los 10 checkpoints de info.checkpoints, en orden
 * Gana el puntaje más bajo, que es el tiempo de carrera más las penalizaciones
 *
 * Entregan solo este archivo, sin package, con la clase pública Bot y los métodos init y next
 * Pueden agregar otras clases no públicas aquí mismo
 */
public class Bot {

    /*
     * Se llama una sola vez al inicio con el mapa completo
     * Aquí pueden guardar info y preparar las estructuras de datos que necesiten
     */
    public void init(RaceInfo info) {
    }

    /*
     * Se llama en cada intersección y debe devolver qué hacer
     * s.node es el nodo donde está el camión y s.nextCheckpoint el índice del checkpoint que sigue
     * s.fuel es el combustible que queda, s.load la carga actual y s.boostsLeft los boosts que quedan
     * s.isClosed, s.trafficFactor y s.currentToll dicen cómo están las vías en este momento
     *
     * Acciones posibles
     * Action.move(e) para salir por la vía e
     * Action.move(e).withRefuel() para recargar en una estación y luego salir por e
     * Action.move(e).withBoost() para recorrer e en la mitad del tiempo
     * Action.waitOneSecond() para esperar
     *
     * Tengan en cuenta el combustible, los cierres, los trancones, los peajes, el peso máximo y la pendiente
     * info.baseTime y info.fuelCost ya calculan el tiempo y el combustible de una vía
     */
    public Action next(RaceState s) {
        return Action.waitOneSecond(); // reemplacen esto por su algoritmo
    }
}
