package minichess.engine;
import minichess.model.*;

public class Evaluador {

    public static int valor(TipoPieza tipo){
        return switch (tipo){
            case PEON -> 100;
            case CABALLO -> 300;
            case ALFIL -> 300;
            case TORRE -> 500;
            case DAMA -> 900;
            case REY -> 0;
        };
    }

    public static int evaluarMaterial(Tabla tabla, Color perspectiva){
        int total = 0;
        for (int fila = 0; fila < Tabla.TAMANO; fila++){
            for (int col = 0; col < Tabla.TAMANO; col++){
               Pieza p = tabla.obtener(fila,col);
               if (p == null) continue;
               int v = valor(p.tipo());
                if (p.color() == perspectiva) {
                    total += v;
                } else {
                    total -= v;
                }
            }
        }
        return total;
    }
    // Las tablas están escritas desde el punto de vista de las BLANCAS:
    // la fila 0 es el lado del rival (arriba) y la fila 4 es la fila de salida.
    private static final int[][] PST_PEON = {
            {  0,  0,  0,  0,  0},
            { 30, 30, 40, 30, 30},
            { 10, 15, 25, 15, 10},
            {  0,  0,  5,  0,  0},
            {  0,  0,  0,  0,  0}
    };
    private static final int[][] PST_CABALLO = {
            {-20, -10, -10, -10, -20},
            {-10,   5,  10,   5, -10},
            {-10,  10,  20,  10, -10},
            {-10,   5,  10,   5, -10},
            {-20, -10, -10, -10, -20}
    };
    private static final int[][] PST_ALFIL = {
            {-10, -5, -5, -5, -10},
            { -5, 10,  5, 10,  -5},
            { -5,  5, 15,  5,  -5},
            { -5, 10,  5, 10,  -5},
            {-10, -5, -5, -5, -10}
    };
    private static final int[][] PST_TORRE = {
            {  0,  0,  5,  0,  0},
            { 10, 10, 10, 10, 10},
            {  0,  0,  0,  0,  0},
            {  0,  0,  0,  0,  0},
            {  0,  0,  5,  0,  0}
    };
    private static final int[][] PST_DAMA = {
            {-10, -5, -5, -5, -10},
            { -5,  0,  5,  0,  -5},
            { -5,  5, 10,  5,  -5},
            { -5,  0,  5,  0,  -5},
            {-10, -5, -5, -5, -10}
    };
    private static final int[][] PST_REY = {
            {-30, -30, -30, -30, -30},
            {-20, -20, -20, -20, -20},
            {-10, -10, -10, -10, -10},
            {  0,   0,   0,   0,   0},
            { 10,  10,  10,  10,  10}
    };
    // Bonus por la casilla en la que está la pieza.
    private static int bonusPosicional(Pieza p, int fila, int col) {
        // Las tablas están hechas para las blancas; para las negras se da la vuelta a las filas.
        int f;
        if (p.color() == Color.BLANCAS) {
            f = fila;
        } else {
            f = Tabla.TAMANO - 1 - fila; // se da la vuelta al tablero para las negras
        }
        int[][] pst = switch (p.tipo()) {
            case PEON    -> PST_PEON;
            case CABALLO -> PST_CABALLO;
            case ALFIL   -> PST_ALFIL;
            case TORRE   -> PST_TORRE;
            case DAMA    -> PST_DAMA;
            case REY     -> PST_REY;
        };
        return pst[f][col];
    }
    // Material + posición, desde la perspectiva indicada.
    public static int evaluar(Tabla tabla, Color perspectiva) {
        int total = 0;
        for (int fila = 0; fila < Tabla.TAMANO; fila++) {
            for (int col = 0; col < Tabla.TAMANO; col++) {
                Pieza p = tabla.obtener(fila, col);
                if (p == null) continue;
                int v = valor(p.tipo()) + bonusPosicional(p, fila, col);
                if (p.color() == perspectiva) {
                    total += v;
                } else {
                    total -= v;
                }
            }
        }
        return total;
    }
}
