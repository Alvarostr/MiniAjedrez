package minichess.engine;
import minichess.model.Color;
import minichess.model.Pieza;
import minichess.model.Tabla;
import minichess.model.TipoPieza;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Posiciones {
    public static Tabla desdeArchivo(Path ruta) throws IOException {
        String texto = Files.readString(ruta, StandardCharsets.UTF_8);
        return desdeTexto(texto);
    }

    public static Tabla desdeTexto(String texto) {
        //Quedarse solo con las líneas útiles
        List<String> filas = new ArrayList<>();
        for (String linea : texto.split("\\R")) { //La \\R sirve para cualquier salto de linea, de Windows o de otro sistema
            String limpia = linea.strip();
            if (limpia.isEmpty() || limpia.startsWith("#")) {
                continue;
            }
            filas.add(limpia.replace(" ", ""));
        }
        if (filas.size() != Tabla.TAMANO) {
            throw new IllegalArgumentException(
                    "Se esperaban " + Tabla.TAMANO + " filas y hay " + filas.size());
        }

        //Colocar las piezas validando cada carácter
        Tabla tabla = new Tabla();
        int reyesBlancos = 0;
        int reyesNegros = 0;

        for (int fila = 0; fila < Tabla.TAMANO; fila++) {
            String linea = filas.get(fila);
            if (linea.length() != Tabla.TAMANO) {
                throw new IllegalArgumentException("La fila " + (fila + 1) + " debe tener "
                        + Tabla.TAMANO + " casillas y tiene " + linea.length());
            }
            for (int col = 0; col < Tabla.TAMANO; col++) {
                char c = linea.charAt(col);
                if (c == '.') {
                    continue;
                }
                Pieza pieza = crearPieza(c);
                if (pieza == null) {
                    throw new IllegalArgumentException("Carácter no válido '" + c
                            + "' en la fila " + (fila + 1) + ", columna " + (col + 1));
                }
                if (pieza.tipo() == TipoPieza.PEON && (fila == 0 || fila == Tabla.TAMANO - 1)) {
                    throw new IllegalArgumentException(
                            "Un peón no puede estar en la primera ni en la última fila");
                }
                if (pieza.tipo() == TipoPieza.REY) {
                    if (pieza.color() == Color.BLANCAS) {
                        reyesBlancos++;
                    } else {
                        reyesNegros++;
                    }
                }
                tabla.colocar(fila, col, pieza);
            }
        }

        //Comprobar que la posición tiene sentido
        if (reyesBlancos != 1 || reyesNegros != 1) {
            throw new IllegalArgumentException("Tiene que haber exactamente un rey de cada color");
        }
        if (GeneradorMovimientos.reyEnJaque(tabla, Color.NEGRAS)) {
            throw new IllegalArgumentException(
                    "El rey negro está en jaque y mueven las blancas: posición imposible");
        }
        return tabla;
    }

    private static Pieza crearPieza(char c) {
        Color color;
        if (Character.isUpperCase(c)) {
            color = Color.BLANCAS;
        } else {
            color = Color.NEGRAS;
        }

        TipoPieza tipo = switch (Character.toUpperCase(c)) {
            case 'K' -> TipoPieza.REY;
            case 'Q' -> TipoPieza.DAMA;
            case 'R' -> TipoPieza.TORRE;
            case 'B' -> TipoPieza.ALFIL;
            case 'N' -> TipoPieza.CABALLO;
            case 'P' -> TipoPieza.PEON;
            default  -> null;
        };

        if (tipo == null) {
            return null;
        }
        return new Pieza(tipo, color);
    }
}


