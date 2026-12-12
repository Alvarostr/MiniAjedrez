package minichess.ui;
import minichess.engine.Algoritmo;
import minichess.engine.GeneradorMovimientos;
import minichess.engine.Minimax;
import minichess.model.Movimiento;
import minichess.model.Tabla;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JDialog;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.Dimension;
import java.util.ArrayList;
import minichess.engine.Posiciones;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;


public class VentanaPrincipal extends JFrame {

    private static final minichess.model.Color HUMANO = minichess.model.Color.BLANCAS;
    private static final minichess.model.Color ORDENADOR = minichess.model.Color.NEGRAS;

    private Tabla tabla;
    private final PanelTablero panelTablero;
    private final JComboBox<Algoritmo> comboAlgoritmo;
    private final JComboBox<Integer> comboProfundidad;
    private final JButton botonNueva;
    private final JButton botonComparar;
    private final JButton botonCargar;
    private final JButton botonEditar;
    private boolean partidaTerminada = false;
    private final JLabel etiquetaEstado;
    private final JTextArea registro;

    public VentanaPrincipal() {
        super("Minichess - Programación Avanzada");

        tabla = new Tabla();
        tabla.posicionInicial();

        panelTablero = new PanelTablero(tabla, HUMANO, m -> alMoverHumano(m));

        comboAlgoritmo = new JComboBox<>(Algoritmo.values());
        comboAlgoritmo.setSelectedItem(Algoritmo.ALFABETA_COMPLETO);

        comboProfundidad = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6});
        comboProfundidad.setSelectedItem(3);

        botonNueva = new JButton("Nueva partida");
        botonNueva.addActionListener(e -> nuevaPartida());

        etiquetaEstado = new JLabel("Tu turno (blancas)");
        etiquetaEstado.setFont(etiquetaEstado.getFont().deriveFont(Font.BOLD));

        registro = new JTextArea(12, 30);
        registro.setEditable(false);
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);
        registro.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        botonComparar = new JButton("Comparar algoritmos (posición actual)");
        botonComparar.addActionListener(e -> compararAlgoritmos());
        botonCargar = new JButton("Cargar posición desde archivo...");
        botonCargar.addActionListener(e -> cargarArchivo());
        botonEditar = new JButton("Editar posición...");
        botonEditar.addActionListener(e -> editarPosicion());
        JPanel controles = new JPanel(new GridLayout(0, 1, 0, 6));
        controles.add(new JLabel("Algoritmo del ordenador:"));
        controles.add(comboAlgoritmo);
        controles.add(new JLabel("Profundidad de búsqueda:"));
        controles.add(comboProfundidad);
        controles.add(botonNueva);
        controles.add(botonComparar);
        controles.add(botonCargar);
        controles.add(botonEditar);
        controles.add(etiquetaEstado);
        controles.add(new JLabel("Registro de jugadas:"));

        JPanel lateral = new JPanel(new BorderLayout(0, 6));
        lateral.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        lateral.add(controles, BorderLayout.NORTH);
        lateral.add(new JScrollPane(registro), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(panelTablero, BorderLayout.CENTER);
        add(lateral, BorderLayout.EAST);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);

        panelTablero.setActivo(true);
    }

    // Flujo de la partida

    private void alMoverHumano(Movimiento m) {
        tabla.aplicar(m);
        panelTablero.setUltimo(m);
        panelTablero.refrescar();
        anotar("Tú:  " + m.notacion());

        if (comprobarFin(ORDENADOR)) {
            return;
        }
        moverOrdenador();
    }

    private void moverOrdenador() {
        panelTablero.setActivo(false);
        activarBotones(false);
        etiquetaEstado.setText("El ordenador está pensando...");

        final Tabla copia = tabla.copiar();
        final Algoritmo algoritmo = (Algoritmo) comboAlgoritmo.getSelectedItem();
        final int profundidad = (Integer) comboProfundidad.getSelectedItem();

        SwingWorker<Minimax.Resultado, Void> trabajador = new SwingWorker<Minimax.Resultado, Void>() {
            @Override
            protected Minimax.Resultado doInBackground() {
                return algoritmo.buscar(copia, ORDENADOR, profundidad);
            }

            @Override
            protected void done() {
                try {
                    Minimax.Resultado r = get();
                    tabla.aplicar(r.movimiento());
                    panelTablero.setUltimo(r.movimiento());
                    panelTablero.refrescar();
                    anotar("PC:  " + r.movimiento().notacion()
                            + "  valor=" + r.valor()
                            + "  nodos=" + r.nodos()
                            + "  " + r.tiempoMs() + " ms"
                            + "  (prof " + profundidad + ")");

                    if (!comprobarFin(HUMANO)) {
                        etiquetaEstado.setText("Tu turno (blancas)");
                        panelTablero.setActivo(true);
                    }
                } catch (Exception ex) {
                    etiquetaEstado.setText("Error: " + ex.getMessage());
                } finally {
                    activarBotones(true);
                }
            }
        };
        trabajador.execute();
    }

    // Comprueba si quien tiene el turno puede mover. Devuelve true si la partida ha terminado.
    private boolean comprobarFin(minichess.model.Color quienMueve) {
        List<Movimiento> legales = GeneradorMovimientos.generarLegales(tabla, quienMueve);
        boolean enJaque = GeneradorMovimientos.reyEnJaque(tabla, quienMueve);

        if (legales.isEmpty()) {
            if (enJaque) {
                if (quienMueve == HUMANO) {
                    etiquetaEstado.setText("Jaque mate: gana el ordenador");
                } else {
                    etiquetaEstado.setText("Jaque mate: ¡has ganado!");
                }
            } else {
                etiquetaEstado.setText("Ahogado: tablas");

            }
            partidaTerminada = true;
            panelTablero.setActivo(false);
            return true;

        }
        if (enJaque) {
            anotar("     ¡Jaque!");
        }
        return false;
    }

    private void nuevaPartida() {
        tabla = new Tabla();
        tabla.posicionInicial();
        panelTablero.setTabla(tabla);
        registro.setText("");
        etiquetaEstado.setText("Tu turno (blancas)");
        panelTablero.setActivo(true);
        partidaTerminada = false;
    }
    private void compararAlgoritmos() {
        if (partidaTerminada) {
            etiquetaEstado.setText("La partida ha terminado: no hay nada que comparar");
            return;
        }

        activarBotones(false);
        panelTablero.setActivo(false);
        etiquetaEstado.setText("Comparando algoritmos...");

        final Tabla copia = tabla.copiar();
        final int profundidad = (Integer) comboProfundidad.getSelectedItem();

        SwingWorker<List<Object[]>, Void> trabajador = new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() {
                List<Object[]> filas = new ArrayList<>();
                long nodosMinimax = 1;

                for (Algoritmo alg : Algoritmo.values()) {
                    // una búsqueda superficial que no se mide
                    alg.buscar(copia, HUMANO, Math.min(profundidad, 3));

                    // busqueda medida
                    Minimax.Resultado r = alg.buscar(copia, HUMANO, profundidad);

                    if (alg == Algoritmo.MINIMAX) {
                        nodosMinimax = r.nodos();
                    }
                    double porcentaje = 100.0 * r.nodos() / nodosMinimax;

                    filas.add(new Object[]{
                            alg.toString(),
                            r.movimiento().notacion(),
                            r.valor(),
                            r.nodos(),
                            r.tiempoMs(),
                            String.format("%.1f %%", porcentaje)
                    });
                }
                return filas;
            }

            @Override
            protected void done() {
                try {
                    mostrarTabla(get(), profundidad);
                } catch (Exception ex) {
                    etiquetaEstado.setText("Error: " + ex.getMessage());
                } finally {
                    activarBotones(true);
                    panelTablero.setActivo(true);
                    etiquetaEstado.setText("Tu turno (blancas)");
                }
            }
        };
        trabajador.execute();
    }

    private void mostrarTabla(List<Object[]> filas, int profundidad) {
        String[] columnas = {"Algoritmo", "Jugada", "Valor", "Nodos", "Tiempo (ms)", "Nodos vs Minimax"};

        DefaultTableModel modelo = new DefaultTableModel(filas.toArray(new Object[0][]), columnas) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tablaResultados = new JTable(modelo);
        tablaResultados.setRowHeight(24);
        tablaResultados.getColumnModel().getColumn(0).setPreferredWidth(260);
        tablaResultados.setPreferredScrollableViewportSize(new Dimension(900, 120));

        JLabel nota = new JLabel("<html>Posición actual, turno de las blancas, profundidad " + profundidad + ".<br>"
                + "El valor del último algoritmo no es comparable con los otros: incluye bonus posicionales.</html>");
        nota.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JDialog dialogo = new JDialog(this, "Comparación de algoritmos", true);
        dialogo.setLayout(new BorderLayout());
        dialogo.add(new JScrollPane(tablaResultados), BorderLayout.CENTER);
        dialogo.add(nota, BorderLayout.SOUTH);
        dialogo.pack();
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    private void anotar(String texto) {
        registro.append(texto + "\n");
        registro.setCaretPosition(registro.getDocument().getLength());
    }
    private void activarBotones(boolean activo) {
        botonNueva.setEnabled(activo);
        botonComparar.setEnabled(activo);
        botonCargar.setEnabled(activo);
        botonEditar.setEnabled(activo);

}
    private void cargarArchivo() {
        File carpetaDatos = new File("datos");
        if (!carpetaDatos.isDirectory()) {
            carpetaDatos = new File("minichess/datos");
        }
        JFileChooser selector = new JFileChooser(carpetaDatos);
        selector.setFileFilter(new FileNameExtensionFilter("Posiciones (*.txt)", "txt"));
        int opcion = selector.showOpenDialog(this);
        if (opcion != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Tabla nueva = Posiciones.desdeArchivo(selector.getSelectedFile().toPath());
            aplicarPosicion(nueva);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Posición no válida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarPosicion() {
        JTextArea area = new JTextArea(tabla.aTexto(), 6, 14);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 18));

        JPanel contenido = new JPanel(new BorderLayout(0, 8));
        contenido.add(new JLabel("<html>Mayúsculas = blancas, minúsculas = negras, . = casilla vacía.<br>"
                + "Después de aceptar, mueven las blancas.</html>"), BorderLayout.NORTH);
        contenido.add(area, BorderLayout.CENTER);

        int opcion = JOptionPane.showConfirmDialog(this, contenido, "Editar posición",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            aplicarPosicion(Posiciones.desdeTexto(area.getText()));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Posición no válida", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aplicarPosicion(Tabla nueva) {
        tabla = nueva;
        panelTablero.setTabla(tabla);
        registro.setText("");
        partidaTerminada = false;
        anotar("Posición cargada. Mueven las blancas.");
        etiquetaEstado.setText("Tu turno (blancas)");
        panelTablero.setActivo(true);
        comprobarFin(HUMANO);
    }

}
