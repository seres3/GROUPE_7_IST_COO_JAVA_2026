package hotel.presentation;

import hotel.metier.*;
import javax.swing.*;

public class FenetrePrincipale extends JFrame {
    public FenetrePrincipale(Utilisateur utilisateur) {
        super("Gestion de l'hôtel - " + utilisateur.getRole());
        setIconImage(new ImageIcon("images/logo.png").getImage());

        JTabbedPane onglets = new JTabbedPane();
        if (utilisateur.getRole() == Role.RECEPTIONNISTE) {
            onglets.addTab("Clients", new PanneauClients());
            onglets.addTab("Réservations", new PanneauReservations());
            onglets.addTab("Arrivées et départs", new PanneauSejours());
        } else {
            onglets.addTab("Chambres", new PanneauChambres());
            onglets.addTab("Planning", new PanneauPlanning());
            onglets.addTab("Statistiques", new PanneauStatistiques());
        }
        add(onglets);

        JMenuBar barre = new JMenuBar();
        JMenu menu = new JMenu("Fichier");
        JMenuItem deconnexion = new JMenuItem("Se déconnecter");
        deconnexion.addActionListener(e -> {
            dispose();
            new FenetreConnexion().setVisible(true);
        });
        menu.add(deconnexion);
        barre.add(menu);
        setJMenuBar(barre);

        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    // Chaque membre remplacera ce panneau provisoire par son écran
    private void ajouter(JTabbedPane onglets, String titre) {
        onglets.addTab(titre, new JPanel());
    }
}