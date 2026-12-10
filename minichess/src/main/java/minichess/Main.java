package minichess;

import minichess.engine.AlfaBeta;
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

            System.out.println("\n--- Comparación Minimax vs AlfaBeta (posición inicial, blancas) ---");
            for (int prof = 1; prof <= 5; prof++) {
                Minimax.Resultado a = new Minimax().mejorMovimiento(juego, Color.BLANCAS, prof);
                Minimax.Resultado b = new AlfaBeta().mejorMovimiento(juego, Color.BLANCAS, prof);
                boolean igual = a.movimiento().equals(b.movimiento()) && a.valor() == b.valor();
                System.out.println("Prof " + prof
                        + " | Minimax: " + a.nodos() + " nodos, " + a.tiempoMs() + " ms"
                        + " | AlfaBeta: " + b.nodos() + " nodos, " + b.tiempoMs() + " ms"
                        + " | mismo resultado: " + igual);
            }
        }

    }


