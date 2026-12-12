package minichess.ui;
import minichess.engine.GeneradorMovimientos;
import minichess.model.Movimiento;
import minichess.model.Pieza;
import minichess.model.Tabla;
import minichess.model.TipoPieza;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class PanelTablero extends JPanel {

    private static final Color CLARA = new Color(240, 217, 181);
    private static final Color OSCURA = new Color(181, 136, 99);
    private static final Color SELECCION = new Color(246, 246, 105, 200);
    private static final Color ULTIMO = new Color(205, 210, 106, 160);
    private static final Color DESTINO = new Color(60, 140, 60, 170);

    private Tabla tabla;
    private final minichess.model.Color colorHumano;
    private final Consumer<Movimiento> alMover;

    private boolean activo = false;
    private int selFila = -1;
    private int selCol = -1;
    private List<Movimiento> destinos = new ArrayList<>();
    private Movimiento ultimo = null;

    public PanelTablero(Tabla tabla, minichess.model.Color colorHumano, Consumer<Movimiento> alMover) {
        this.tabla = tabla;
        this.colorHumano = colorHumano;
        this.alMover = alMover;
        setPreferredSize(new Dimension(500, 500));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clicEn(e.getX(), e.getY());
            }
        });
    }

    //  Métodos que usa la ventana

    public void setTabla(Tabla tabla) {
        this.tabla = tabla;
        this.ultimo = null;
        limpiarSeleccion();
        repaint();
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
        if (!activo) {
            limpiarSeleccion();
        }
        repaint();
    }

    public void setUltimo(Movimiento ultimo) {
        this.ultimo = ultimo;
    }

    public void refrescar() {
        limpiarSeleccion();
        repaint();
    }

    // Clics

    private void clicEn(int x, int y) {
        if (!activo) {
            return;
        }
        int lado = ladoCasilla();
        if (lado == 0) {
            return;
        }
        int col = x / lado;
        int fila = y / lado;
        if (!Tabla.dentro(fila, col)) {
            return;
        }

        // 1. Si hay una pieza seleccionada y se pulsa uno de sus destinos: mover
        for (Movimiento m : destinos) {
            if (m.filaDestino() == fila && m.colDestino() == col) {
                limpiarSeleccion();
                alMover.accept(m);
                return;
            }
        }

        // 2. Si no, intentar seleccionar una pieza propia
        Pieza p = tabla.obtener(fila, col);
        if (p != null && p.color() == colorHumano) {
            selFila = fila;
            selCol = col;
            destinos = movimientosDesde(fila, col);
        } else {
            limpiarSeleccion();
        }
        repaint();
    }

    private List<Movimiento> movimientosDesde(int fila, int col) {
        List<Movimiento> resultado = new ArrayList<>();
        for (Movimiento m : GeneradorMovimientos.generarLegales(tabla, colorHumano)) {
            if (m.filaOrigen() == fila && m.colOrigen() == col) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    private void limpiarSeleccion() {
        selFila = -1;
        selCol = -1;
        destinos = new ArrayList<>();
    }

    // ---------- Dibujo ----------

    private int ladoCasilla() {
        return Math.min(getWidth(), getHeight()) / Tabla.TAMANO;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int lado = ladoCasilla();

        for (int fila = 0; fila < Tabla.TAMANO; fila++) {
            for (int col = 0; col < Tabla.TAMANO; col++) {
                int x = col * lado;
                int y = fila * lado;

                // 1. Fondo de la casilla (alterna claro y oscuro)
                if ((fila + col) % 2 == 0) {
                    g2.setColor(CLARA);
                } else {
                    g2.setColor(OSCURA);
                }
                g2.fillRect(x, y, lado, lado);

                // 2. Resaltados
                if (esDelUltimoMovimiento(fila, col)) {
                    g2.setColor(ULTIMO);
                    g2.fillRect(x, y, lado, lado);
                }
                if (fila == selFila && col == selCol) {
                    g2.setColor(SELECCION);
                    g2.fillRect(x, y, lado, lado);
                }

                // 3. Pieza
                Pieza p = tabla.obtener(fila, col);
                if (p != null) {
                    dibujarPieza(g2, p, x, y, lado);
                }

                // 4. Punto en las casillas a las que se puede mover la pieza seleccionada
                if (esDestino(fila, col)) {
                    int d = lado / 3;
                    g2.setColor(DESTINO);
                    g2.fillOval(x + (lado - d) / 2, y + (lado - d) / 2, d, d);
                }
            }
        }
    }

    private boolean esDelUltimoMovimiento(int fila, int col) {
        if (ultimo == null) {
            return false;
        }
        boolean origen = (fila == ultimo.filaOrigen() && col == ultimo.colOrigen());
        boolean destino = (fila == ultimo.filaDestino() && col == ultimo.colDestino());
        return origen || destino;
    }

    private boolean esDestino(int fila, int col) {
        for (Movimiento m : destinos) {
            if (m.filaDestino() == fila && m.colDestino() == col) {
                return true;
            }
        }
        return false;
    }

    private void dibujarPieza(Graphics2D g2, Pieza p, int x, int y, int lado) {
        g2.setFont(new Font("Segoe UI Symbol", Font.PLAIN, (int) (lado * 0.75)));
        FontMetrics fm = g2.getFontMetrics();

        String solido = glifoSolido(p.tipo());
        int tx = x + (lado - fm.stringWidth(solido)) / 2;
        int ty = y + (lado - fm.getHeight()) / 2 + fm.getAscent();

        if (p.color() == minichess.model.Color.BLANCAS) {
            // Blancas: figura rellena de blanco y contorno negro encima
            g2.setColor(Color.WHITE);
            g2.drawString(solido, tx, ty);
            g2.setColor(Color.BLACK);
            g2.drawString(glifoContorno(p.tipo()), tx, ty);
        } else {
            // Negras: figura rellena de negro
            g2.setColor(Color.BLACK);
            g2.drawString(solido, tx, ty);
        }
    }

    private String glifoSolido(TipoPieza tipo) {
        return switch (tipo) {
            case REY     -> "\u265A";
            case DAMA    -> "\u265B";
            case TORRE   -> "\u265C";
            case ALFIL   -> "\u265D";
            case CABALLO -> "\u265E";
            case PEON    -> "\u265F";
        };
    }

    private String glifoContorno(TipoPieza tipo) {
        return switch (tipo) {
            case REY     -> "\u2654";
            case DAMA    -> "\u2655";
            case TORRE   -> "\u2656";
            case ALFIL   -> "\u2657";
            case CABALLO -> "\u2658";
            case PEON    -> "\u2659";
        };
    }
}
