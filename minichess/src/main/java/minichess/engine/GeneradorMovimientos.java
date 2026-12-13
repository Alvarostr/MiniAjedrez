package minichess.engine;

import minichess.model.*;

import java.awt.font.FontRenderContext;
import java.util.ArrayList;
import java.util.IllegalFormatCodePointException;
import java.util.List;



public class GeneradorMovimientos {

    private static final int [][] SALTOS_CABALLO = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };
    private static final int [][] DIR_RECTAS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };
    private static final int [][] DIR_DIAGONALES = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };
    private static final int[][] DIR_TODAS = {
            {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    public static List<Movimiento>generar(Tabla tabla, Color turno){
        List<Movimiento> movimientos = new ArrayList<>();
        for (int fila = 0; fila < Tabla.TAMANO; fila++) {
            for (int col = 0; col < Tabla.TAMANO; col++){
                Pieza p = tabla.obtener(fila, col);
                if (p == null || p.color() != turno) continue;

                switch (p.tipo()){
                    case CABALLO -> saltar(tabla, p, fila, col, SALTOS_CABALLO, movimientos);
                    case REY -> saltar(tabla, p, fila, col, DIR_TODAS, movimientos);
                    case TORRE -> deslizar(tabla, p, fila, col, DIR_RECTAS, movimientos);
                    case ALFIL -> deslizar(tabla, p, fila, col, DIR_DIAGONALES, movimientos);
                    case DAMA -> deslizar(tabla, p, fila, col, DIR_RECTAS, movimientos);
                    case PEON -> peon(tabla, p, fila, col, movimientos);
                }
            }
        }
        return movimientos;
    }

    //UN REY QUEDA EN JAQUE SI HAY UN MOVIMIENTO PSEUDOLEGAL DEL RIVAL TERMINA EN SU CASILLA
public static boolean reyEnJaque(Tabla tabla, Color color){
        int[] rey = tabla.buscarRey(color);
        if (rey == null) return false;
        for (Movimiento m : generar(tabla, color.opuesto())){
            if (m.filaDestino() == rey[0] && m.colDestino() == rey[1]) return true;
        }
        return false;
}

   //MOVIMIENTOS QUE NO DEJAN AL REY EN JAQUE
    public static List<Movimiento> generarLegales(Tabla tabla, Color turno){
        List<Movimiento> legales = new ArrayList<>();
        for (Movimiento m : generar(tabla, turno)){
            Pieza movida = tabla.obtener(m.filaOrigen(), m.colOrigen());
            Pieza capturada = tabla.aplicar(m);
            if (!reyEnJaque(tabla, turno)){
                legales.add(m);
            }
            tabla.deshacer(m, movida, capturada);
        }
        return legales;
    }


    // REY Y CABALLO TIENEN UN UNICO SALTO POR CADA DESPLAZAMIENTO POSIBLE
private static void saltar(Tabla tabla, Pieza p, int fila, int col, int[][] desplazamientos, List<Movimiento> out) {
        for (int[] d: desplazamientos){
            int nf = fila + d[0];
            int nc = col + d[1];
            if (!Tabla.dentro(nf, nc)) continue;
            Pieza destino = tabla.obtener(nf, nc);
            if (destino == null || destino.color() != p.color()){
                out.add(new Movimiento(fila, col, nf, nc));
            }
        }

    }
    //TORRE, ALFIL Y DAMA AVANZAN EN LINEA HASTA CHOCHAR CON UNA PIEZA O CON EL BORDE
    private static void deslizar(Tabla tabla, Pieza p, int fila, int col, int[][] direcciones, List<Movimiento> out) {
        for (int[] d : direcciones){
            int nf = fila + d[0];
            int nc = col + d[1];
            while (Tabla.dentro(nf, nc)){
                Pieza destino = tabla.obtener(nf, nc);
                if (destino == null){
                    out.add(new Movimiento(fila, col, nf, nc));
                }else{
                    if (destino.color() != p.color()){
                        out.add(new Movimiento(fila, col, nf, nc)); //AQUI LO CAPTURA
                    }
                    break;
                }
                nf += d[0];
                nc += d[1];
            }

        }
    }

    private static void peon(Tabla tabla, Pieza p, int fila, int col, List<Movimiento> out) {
       int dir = (p.color() == Color.BLANCAS) ? -1 :  1;
       int nf = fila + dir;
       if (!Tabla.dentro(nf,col))return;

       if (tabla.obtener(nf,col) == null){
           out.add(new Movimiento(fila, col, nf, col));
       }
       for (int dc = -1; dc <= 1; dc += 2 ) {
           int nc = col + dc;
           if (!Tabla.dentro(nf, nc)) continue;
           Pieza destino = tabla.obtener(nf, nc);
           if (destino !=  null && destino.color() != p.color()){
               out.add(new Movimiento(fila, col, nf, nc));
           }
       }
    }
}
