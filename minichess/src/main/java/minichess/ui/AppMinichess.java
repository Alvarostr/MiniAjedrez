package minichess.ui;
import javax.swing.SwingUtilities;

public class AppMinichess {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
