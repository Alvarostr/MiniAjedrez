package minichess;

import minichess.engine.*;
import minichess.model.*;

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

        // System.out.println("\n--- AlfaBeta sin ordenar vs AlfaBeta ordenando ---");
        // for (int prof = 1; prof <= 6; prof++) {
        // Minimax.Resultado a = new AlfaBeta().mejorMovimiento(juego, Color.BLANCAS, prof);
        //  Minimax.Resultado b = new AlfaBeta(true).mejorMovimiento(juego, Color.BLANCAS, prof);
        //  System.out.println("Prof " + prof
        //    + " | Sin ordenar: " + a.nodos() + " nodos, " + a.tiempoMs() + " ms"
        //    + " | Ordenando: " + b.nodos() + " nodos, " + b.tiempoMs() + " ms"
        //    + " | mismo valor: " + (a.valor() == b.valor())
        //    + " | jugadas: " + a.movimiento() + " / " + b.movimiento());

        System.out.println("\n--- Evaluación material vs posicional (AlfaBeta con ordenación) ---");
        for (int prof = 1; prof <= 5; prof++) {
            Minimax.Resultado a = new AlfaBeta(true, false).mejorMovimiento(juego, Color.BLANCAS, prof);
            Minimax.Resultado b = new AlfaBeta(true, true).mejorMovimiento(juego, Color.BLANCAS, prof);
            System.out.println("Prof " + prof
                    + " | Material: " + a.movimiento() + " valor=" + a.valor() + " (" + a.nodos() + " nodos)"
                    + " | Posicional: " + b.movimiento() + " valor=" + b.valor() + " (" + b.nodos() + " nodos)");
        }

        Tabla simetrica = new Tabla();
        simetrica.posicionInicial();
        System.out.println("Material (inicial): " + Evaluador.evaluarMaterial(simetrica, Color.BLANCAS));
        System.out.println("Posicional (inicial): " + Evaluador.evaluar(simetrica, Color.BLANCAS));

        Tabla centro = new Tabla();
        centro.colocar(2, 2, new Pieza(TipoPieza.CABALLO, Color.BLANCAS));
        Tabla esquina = new Tabla();
        esquina.colocar(0, 0, new Pieza(TipoPieza.CABALLO, Color.BLANCAS));
        System.out.println("Caballo en el centro: " + Evaluador.evaluar(centro, Color.BLANCAS));
        System.out.println("Caballo en la esquina: " + Evaluador.evaluar(esquina, Color.BLANCAS));

        Jugador material4 = new Jugador("Material", 4, true, false);
        Jugador posicional4 = new Jugador("Posicional", 4, true, true);
        Torneo.enfrentar(posicional4, material4, 100, 6);
    }


}





