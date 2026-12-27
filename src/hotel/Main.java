package hotel;

import hotel.presentation.FenetreConnexion;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FenetreConnexion().setVisible(true));
    }
}