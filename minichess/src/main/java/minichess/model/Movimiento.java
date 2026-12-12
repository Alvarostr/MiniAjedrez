package minichess.model;

public record Movimiento(int filaOrigen, int colOrigen, int filaDestino, int colDestino) {

    public String notacion() {
        return casilla(filaOrigen, colOrigen) + "-" + casilla(filaDestino, colDestino);
    }

    private static String casilla(int fila, int col) {
        char letra = (char) ('a' + col);
        int numero = Tabla.TAMANO - fila;
        return "" + letra + numero;
    }
}