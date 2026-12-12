package minichess.engine;
import minichess.model.*;


public enum Algoritmo {
    MINIMAX("Minimax (material)"),
    ALFABETA("AlfaBeta (material)"),
    ALFABETA_ORDEN("AlfaBeta + ordenación (material)"),
    ALFABETA_COMPLETO("AlfaBeta + ordenación + posicional");

    private final String nombre;

    Algoritmo(String nombre) {
        this.nombre = nombre;
    }

    public Minimax.Resultado buscar(Tabla tabla, Color turno, int profundidad) {
        if (this == MINIMAX) {
            return new Minimax().mejorMovimiento(tabla, turno, profundidad);
        } else if (this == ALFABETA) {
            return new AlfaBeta(false, false).mejorMovimiento(tabla, turno, profundidad);
        } else if (this == ALFABETA_ORDEN) {
            return new AlfaBeta(true, false).mejorMovimiento(tabla, turno, profundidad);
        } else {
            return new AlfaBeta(true, true).mejorMovimiento(tabla, turno, profundidad);
        }
    }

    @Override
    public String toString() {
        return nombre;
    }
}
