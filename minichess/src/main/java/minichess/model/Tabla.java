package minichess.model;

public class Tabla {
    public static final int TAMANO = 5;
    private final Pieza[][] casillas = new Pieza[TAMANO][TAMANO];

    public Pieza obtener(int fila, int col) { return casillas[fila][col]; }
    public void colocar(int fila, int col, Pieza p) { casillas[fila][col] = p; }

    public static boolean dentro(int fila, int col) {
        return fila >= 0 && fila < TAMANO && col >= 0 && col < TAMANO;
    }

    // Posición inicial de Gardner. La fila 0 es la de arriba (negras) y la 4 la de abajo (blancas).
    public void posicionInicial() {
        TipoPieza[] filaFondo = {
                TipoPieza.TORRE, TipoPieza.CABALLO, TipoPieza.ALFIL, TipoPieza.DAMA, TipoPieza.REY
        };
        for (int col = 0; col < TAMANO; col++) {
            colocar(0, col, new Pieza(filaFondo[col], Color.NEGRAS));
            colocar(1, col, new Pieza(TipoPieza.PEON, Color.NEGRAS));
            colocar(3, col, new Pieza(TipoPieza.PEON, Color.BLANCAS));
            colocar(4, col, new Pieza(filaFondo[col], Color.BLANCAS));
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int fila = 0; fila < TAMANO; fila++) {
            sb.append(TAMANO - fila).append("  ");
            for (int col = 0; col < TAMANO; col++) {
                Pieza p = casillas[fila][col];
                sb.append(p == null ? '.' : p.simbolo()).append(' ');
            }
            sb.append('\n');
        }
        sb.append("\n   a b c d e");
        return sb.toString();
    }
}
