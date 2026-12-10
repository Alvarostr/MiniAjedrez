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
}
