package minichess.engine;

import minichess.model.*;
import java.util.Comparator;
import java.util.List;

public class OrdenadorMovimientos {

    //ORDENAR LA LISTA DE MAYOR A MENOR PUNTUACION
    public static void ordenar(Tabla tabla, List<Movimiento> movimientos) {
        movimientos.sort(
                Comparator.comparingInt((Movimiento m) -> puntuar(tabla, m)).reversed()
        );
    }

    private static int puntuar(Tabla tabla, Movimiento m) {
        Pieza atacante = tabla.obtener(m.filaOrigen(), m.colOrigen());
        Pieza victima = tabla.obtener(m.filaDestino(), m.colDestino());

        int puntos = 0;
        if (victima != null) {
            puntos += 10 * Evaluador.valor(victima.tipo()) - Evaluador.valor(atacante.tipo());
        }
        if (atacante.tipo() == TipoPieza.PEON) {
            int ultimaFila = (atacante.color() == Color.BLANCAS) ? 0 : Tabla.TAMANO - 1;
            if (m.filaDestino() == ultimaFila) {
                puntos += Evaluador.valor(TipoPieza.DAMA);
            }
        }
        return puntos;
    }
}