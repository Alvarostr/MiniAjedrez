package minichess.model;

import java.awt.font.FontRenderContext;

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
     //HACE EL MOVIMIENTO Y DEVUELVE LA PIEZA CAPTURADA (o null) SI UN PEON
    //LLEGA AL FONDO, CORONA A  DAMA
    public Pieza aplicar(Movimiento m){
        Pieza movida = casillas[m.filaOrigen()][m.colOrigen()];
        Pieza capturada = casillas[m.filaDestino()][m.colDestino()];

        casillas[m.filaOrigen()][m.colOrigen()] = null;

        Pieza resultado = movida;
        if (movida.tipo() == TipoPieza.PEON){
            int ultimaFila = (movida.color() == Color.BLANCAS) ? 0 : TAMANO - 1;
            if (m.filaDestino() == ultimaFila){
                resultado = new Pieza(TipoPieza.DAMA, movida.color());
            }
        }
        casillas[m.filaDestino()][m.colDestino()] = resultado;
        return capturada;
    }
    //REVERTIMOS UN MOVIMIENTO. NOS HACE FALTA LA PIEZA ORIGINAL Y LA CAPTURADA
    public void deshacer(Movimiento m, Pieza movida, Pieza capturada){
        casillas[m.filaOrigen()][m.colOrigen()] = movida;
        casillas[m.filaDestino()][m.colDestino()] = capturada;
    }
    //DEVUELVE LA FILA Y COLUMNA DEL REY DE ESE COLOR O NULL SI NO ESTA
    public int[] buscarRey(Color color){
        for (int fila = 0; fila < TAMANO; fila++){
            for (int col = 0; col < TAMANO; col++){
                Pieza p = casillas[fila][col];
                if (p != null && p.tipo() == TipoPieza.REY && p.color() == color){
                    return new int []{fila, col};
                }
            }
        }
        return null;
    }
    public Tabla copiar() {
        Tabla copia = new Tabla();
        for (int fila = 0; fila < TAMANO; fila++) {
            for (int col = 0; col < TAMANO; col++) {
                copia.casillas[fila][col] = casillas[fila][col];
            }
        }
        return copia;

    }
    public String aTexto() {
        StringBuilder sb = new StringBuilder();
        for (int fila = 0; fila < TAMANO; fila++) {
            for (int col = 0; col < TAMANO; col++) {
                Pieza p = casillas[fila][col];
                if (p == null) {
                    sb.append('.');
                } else {
                    sb.append(p.simbolo());
                }
                if (col < TAMANO - 1) {
                    sb.append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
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
