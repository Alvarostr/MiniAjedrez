package minichess.model;

public record Pieza (TipoPieza tipo, Color color) {

    public char simbolo() {
        char c = switch (tipo) {
            case REY     -> 'K';
            case DAMA    -> 'Q';
            case TORRE   -> 'R';
            case ALFIL   -> 'B';
            case CABALLO -> 'N';
            case PEON    -> 'P';
        };
        return color == Color.BLANCAS ? c : Character.toLowerCase(c);
    }
}