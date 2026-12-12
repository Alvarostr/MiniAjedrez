package minichess.engine;
import minichess.model.*;

public class Jugador {
    private final String nombre;
    private final int profundidad;
    private final boolean ordenar;
    private final boolean posicional;

    public Jugador(String nombre, int profundidad, boolean ordenar, boolean posicional) {
        this.nombre = nombre;
        this.profundidad = profundidad;
        this.ordenar = ordenar;
        this.posicional = posicional;

}
    public String getNombre() {
        return nombre;
    }
    public Movimiento elegirMovimiento(Tabla tabla, Color color) {
        AlfaBeta motor = new AlfaBeta(ordenar, posicional);
        Minimax.Resultado r = motor.mejorMovimiento(tabla, color, profundidad);
        return r.movimiento();
    }
}