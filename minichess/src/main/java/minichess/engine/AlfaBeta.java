package minichess.engine;

import minichess.model.*;

import java.security.CodeSigner;
import java.util.List;

public class AlfaBeta {

    private static final int MATE = 100_000;
    private long nodos;

    private final boolean ordenar;
    private final boolean posicional;

    public AlfaBeta() {
        this(false, false);
    }

    public AlfaBeta(boolean ordenar) {
        this(ordenar, false);
    }

    public AlfaBeta(boolean ordenar, boolean posicional) {
        this.ordenar = ordenar;
        this.posicional = posicional;
    }
    public Minimax.Resultado mejorMovimiento(Tabla tabla, Color turno, int profundidad){
        nodos = 0;
        long inicio = System.nanoTime();

        Movimiento mejor = null;
        int alfa = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        List<Movimiento> movimientosRaiz = GeneradorMovimientos.generarLegales(tabla, turno);
        if (ordenar) OrdenadorMovimientos.ordenar(tabla, movimientosRaiz);


        for (Movimiento m : movimientosRaiz) {
            Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
            Pieza capturada = tabla.aplicar(m);
            int valor = alfaBeta(tabla,turno.opuesto(), turno, profundidad - 1, alfa, beta);
            tabla.deshacer(m, movida, capturada);

            if (valor > alfa){
                alfa = valor;
                mejor = m;
            }
        }
        long ms = (System.nanoTime() - inicio) / 1_000_000;
        return new Minimax.Resultado(mejor, alfa, nodos, ms);
    }

    private int alfaBeta(Tabla tabla, Color turnoActual, Color jugadorRaiz, int profundidad, int alfa, int beta) {
        nodos++;

        List<Movimiento> legales = GeneradorMovimientos.generarLegales(tabla, turnoActual);
        if (legales.isEmpty()){
            if (GeneradorMovimientos.reyEnJaque(tabla, turnoActual)){
                return (turnoActual == jugadorRaiz) ? -(MATE + profundidad) : (MATE + profundidad);
            }
            return 0;
        }
        if (profundidad == 0) {
            if (posicional) {
                return Evaluador.evaluar(tabla, jugadorRaiz);
            } else {
                return Evaluador.evaluarMaterial(tabla, jugadorRaiz);
            }

        }
        if (ordenar) OrdenadorMovimientos.ordenar(tabla, legales);

        boolean maximiza = (turnoActual == jugadorRaiz);

        if (maximiza){
            int mejor = Integer.MIN_VALUE;
            for (Movimiento m : legales){
                Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
                Pieza capturada = tabla.aplicar(m);
                int valor = alfaBeta(tabla, turnoActual.opuesto(), jugadorRaiz, profundidad -1, alfa, beta);
                tabla.deshacer(m, movida, capturada);

                mejor = Math.max(mejor, valor);
                alfa = Math.max(alfa, mejor);
                if (alfa >= beta) break; //PODA: EL RIVAL NO PERMITIRA LLEGAR AQUI
            }
            return mejor;
        }else{
            int mejor = Integer.MAX_VALUE;
            for (Movimiento m : legales){
                Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
                Pieza capturada = tabla.aplicar(m);
                int valor = alfaBeta(tabla, turnoActual.opuesto(), jugadorRaiz, profundidad -1, alfa, beta);
                tabla.deshacer(m, movida, capturada);

                mejor = Math.min(mejor, valor);
                beta = Math.min(beta, mejor);
                if (alfa >= beta) break;//PODA: YA TIENE OTRA MEJOR EN OTRA RAMA
            }
            return mejor;
        }
    }

}
