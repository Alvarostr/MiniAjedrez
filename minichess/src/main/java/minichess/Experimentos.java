package minichess;

import minichess.engine.*;
import minichess.model.*;
import java.util.List;
import java.io.IOException;
import java.nio.file.Path;

public class Experimentos {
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

         System.out.println("\n--- AlfaBeta sin ordenar vs AlfaBeta ordenando ---");
         for (int prof = 1; prof <= 6; prof++) {
         Minimax.Resultado a = new AlfaBeta().mejorMovimiento(juego, Color.BLANCAS, prof);
          Minimax.Resultado b = new AlfaBeta(true).mejorMovimiento(juego, Color.BLANCAS, prof);
          System.out.println("Prof " + prof
            + " | Sin ordenar: " + a.nodos() + " nodos, " + a.tiempoMs() + " ms"
            + " | Ordenando: " + b.nodos() + " nodos, " + b.tiempoMs() + " ms"
            + " | mismo valor: " + (a.valor() == b.valor())
            + " | jugadas: " + a.movimiento() + " / " + b.movimiento());

             }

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

        Jugador material3 = new Jugador("Material prof 3", 3, true, false);
        Jugador posicional3 = new Jugador("Posicional prof 3", 3, true, true);
        Torneo.enfrentar(posicional3, material3, 100, 6);

        Jugador material4 = new Jugador("Material prof 4", 4, true, false);
        Jugador posicional4 = new Jugador("Posicional prof 4", 4, true, true);
        Torneo.enfrentar(posicional4, material4, 100, 6);

        System.out.println("\n--- Carga de posiciones ---");
        String[] archivos = {"inicial", "medio-juego-1", "mate-en-1", "final-coronacion"};
        for (String nombre : archivos) {
            try {
                Tabla t = Posiciones.desdeArchivo(Path.of("datos", nombre + ".txt"));
                System.out.println(nombre + ":\n" + t);
                Minimax.Resultado r = new AlfaBeta(true, true).mejorMovimiento(t, Color.BLANCAS, 4);
                System.out.println("Mejor jugada de las blancas: " + r.movimiento().notacion()
                        + "  valor=" + r.valor() + "\n");
            } catch (IOException | IllegalArgumentException e) {
                System.out.println(nombre + " -> error: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                System.out.println("   (se buscó en: " + Path.of("datos").toAbsolutePath() + ")");
            }
        }
    }


}





