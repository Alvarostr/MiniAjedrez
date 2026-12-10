package minichess;

import minichess.engine.Minimax;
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

        Tabla prueba = new Tabla();
        prueba.colocar(4, 4, new Pieza(TipoPieza.REY, Color.BLANCAS));
        prueba.colocar(0, 4, new Pieza(TipoPieza.TORRE, Color.NEGRAS));
        prueba.colocar(0, 0, new Pieza(TipoPieza.REY, Color.NEGRAS));

        System.out.println("\n" + prueba);
        System.out.println("¿Blancas en jaque? " + GeneradorMovimientos.reyEnJaque(prueba, Color.BLANCAS));
        System.out.println("Pseudolegales: " + GeneradorMovimientos.generar(prueba, Color.BLANCAS).size());
        System.out.println("Legales: " + GeneradorMovimientos.generarLegales(prueba, Color.BLANCAS).size());

        Tabla juego = new Tabla();
        juego.posicionInicial();
        for (int prof = 1; prof <= 4; prof++){
            Minimax.Resultado r = new Minimax().mejorMovimiento(juego, Color.BLANCAS, prof);
            System.out.println("Profundidad " + prof + " -> " + r.movimiento()
                    + " | valor=" + r.valor() + " | nodos=" + r.nodos() + " | " + r.tiempoMs() + " ms ");
        }

    }

}
