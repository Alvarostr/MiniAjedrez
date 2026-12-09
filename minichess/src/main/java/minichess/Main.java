package minichess;

import minichess.model.*;
import minichess.engine.GeneradorMovimientos;
import java.util.List;


public class Main {
    public static void main(String[] args) {
        Tabla tabla = new Tabla();
        tabla.posicionInicial();
        System.out.println(tabla);

        List<Movimiento> movs = GeneradorMovimientos.generar(tabla, Color.BLANCAS);
        System.out.println("\nMovimientos de las blancas: " + movs.size());
        movs.forEach(System.out::println);
    }
}
