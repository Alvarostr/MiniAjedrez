package minichess.engine;

public class Torneo {

    public static void enfrentar(Jugador a, Jugador b, int aperturas, int aperturaAleatoria) {
        int victoriasA = 0;
        int victoriasB = 0;
        int ahogados = 0;
        int porLimite = 0;
        long inicio = System.nanoTime();

        for (int semilla = 1; semilla <= aperturas; semilla++) {
            // Partida 1: A juega con blancas
            Partida.Resultado r1 = Partida.jugar(a, b, semilla, aperturaAleatoria);
            if (r1 == Partida.Resultado.GANAN_BLANCAS) {
                victoriasA++;
            } else if (r1 == Partida.Resultado.GANAN_NEGRAS) {
                victoriasB++;
            } else if (r1 == Partida.Resultado.TABLAS) {
                ahogados++;
            } else {
                porLimite++;
            }

            // Partida 2: misma apertura, colores intercambiados
            Partida.Resultado r2 = Partida.jugar(b, a, semilla, aperturaAleatoria);
            if (r2 == Partida.Resultado.GANAN_BLANCAS) {
                victoriasB++;
            } else if (r2 == Partida.Resultado.GANAN_NEGRAS) {
                victoriasA++;
            } else if (r2 == Partida.Resultado.TABLAS) {
                ahogados++;
            } else {
                porLimite++;
            }
        }

        long ms = (System.nanoTime() - inicio) / 1_000_000;
        System.out.println("\n=== " + a.getNombre() + " vs " + b.getNombre()
                + " (" + (aperturas * 2) + " partidas, " + ms + " ms) ===");
        System.out.println(a.getNombre() + " gana: " + victoriasA);
        System.out.println(b.getNombre() + " gana: " + victoriasB);
        System.out.println("Tablas por ahogado: " + ahogados);
        System.out.println("Tablas por límite de jugadas: " + porLimite);
    }
}

