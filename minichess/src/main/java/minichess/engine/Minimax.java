package minichess.engine;


import minichess.model.*;
import java.util.List;


public class Minimax {

    private static final int MATE = 100_000;
    private long nodos;

    public record Resultado(Movimiento movimiento, int valor, long nodos, long tiempoMs){ }

    public Resultado mejorMovimiento(Tabla tabla, Color turno, int profundidad){
        nodos = 0;
        long inicio = System.nanoTime();

        Movimiento mejor = null;
        int mejorValor = Integer.MIN_VALUE;


        for (Movimiento m : GeneradorMovimientos.generarLegales(tabla, turno)){
            Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
            Pieza capturada = tabla.aplicar(m);

            int valor = minimax(tabla, turno.opuesto(), turno, profundidad - 1);
            tabla.deshacer(m, movida, capturada);

            if (valor > mejorValor){
                mejorValor = valor;
                mejor = m;
            }
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        return new Resultado(mejor, mejorValor, nodos, ms);
    }

    private int minimax(Tabla tabla, Color turnoActual, Color jugadorRaiz, int profundidad) {
        nodos++;

        List<Movimiento> legales = GeneradorMovimientos.generarLegales(tabla, turnoActual);
        if (legales.isEmpty()){
            if (GeneradorMovimientos.reyEnJaque(tabla, turnoActual)){
                return (turnoActual == jugadorRaiz) ? -(MATE + profundidad) : (MATE + profundidad);
            }
            return 0;
        }
        if (profundidad == 0){
            return Evaluador.evaluarMaterial(tabla, jugadorRaiz);
        }
        boolean maximiza = (turnoActual == jugadorRaiz);
        int mejor = maximiza ? Integer.MIN_VALUE: Integer.MAX_VALUE;

        for (Movimiento m : legales){
            Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
            Pieza capturada = tabla.aplicar(m);
            int valor = minimax(tabla, turnoActual.opuesto(), jugadorRaiz, profundidad -1);
            tabla.deshacer(m, movida, capturada);

            mejor = maximiza ? Math.max(mejor, valor) : Math.min(mejor, valor);
        }
        return mejor;
    }

}
