package minichess.engine;
import minichess.model.*;
import java.util.List;
import java.util.Random;


public class Partida {
    public enum Resultado { GANAN_BLANCAS, GANAN_NEGRAS, TABLAS, TABLAS_LIMITE }

    private static final int MAX_MEDIAS_JUGADAS = 100;

    public static Resultado jugar(Jugador blancas, Jugador negras, long semilla, int aperturaAleatoria) {
        Tabla tabla = new Tabla();
        tabla.posicionInicial();
        Color turno = Color.BLANCAS;
        Random azar = new Random(semilla);

        // Fase 1: jugadas aleatorias para variar la apertura
        for (int i = 0; i < aperturaAleatoria; i++) {
            List<Movimiento> legales = GeneradorMovimientos.generarLegales(tabla, turno);
            if (legales.isEmpty()) {
                break;
            }
            Movimiento elegido = legales.get(azar.nextInt(legales.size()));
            tabla.aplicar(elegido);
            turno = turno.opuesto();
        }

        // Fase 2: juegan los motores
        for (int i = 0; i < MAX_MEDIAS_JUGADAS; i++) {
            List<Movimiento> legales = GeneradorMovimientos.generarLegales(tabla, turno);

            if (legales.isEmpty()) {
                if (GeneradorMovimientos.reyEnJaque(tabla, turno)) {
                    // jaque mate: pierde quien tiene el turno
                    if (turno == Color.BLANCAS) {
                        return Resultado.GANAN_NEGRAS;
                    } else {
                        return Resultado.GANAN_BLANCAS;
                    }
                }
                return Resultado.TABLAS; // ahogado
            }

            Jugador actual;
            if (turno == Color.BLANCAS) {
                actual = blancas;
            } else {
                actual = negras;
            }

            Movimiento m = actual.elegirMovimiento(tabla, turno);
            tabla.aplicar(m);
            turno = turno.opuesto();
        }
        return Resultado.TABLAS_LIMITE; // límite de jugadas alcanzado
    }
}



