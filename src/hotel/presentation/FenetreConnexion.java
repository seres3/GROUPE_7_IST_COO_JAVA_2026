package hotel.presentation;

import hotel.dao.UtilisateurDAO;
import hotel.metier.Utilisateur;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.*;

public class FenetreConnexion extends JFrame {
    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMdp = new JPasswordField();

    public FenetreConnexion() {
        super("Connexion");
        setLayout(new GridLayout(3, 2, 10, 10));
        add(new JLabel("Identifiant :"));
        add(champLogin);
        add(new JLabel("Mot de passe :"));
        add(champMdp);
        JButton bouton = new JButton("Se connecter");
        add(new JLabel());
        add(bouton);
        bouton.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(bouton);
        setSize(350, 160);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void connecter() {
        String login = champLogin.getText().trim();
        String mdp = new String(champMdp.getPassword());
        try {
            for (Utilisateur u : new UtilisateurDAO().charger()) {
                if (u.getLogin().equals(login) && u.verifierMotDePasse(mdp)) {
                    new FenetrePrincipale(u).setVisible(true);
                    dispose();
                    return;
                }
            }
            erreur("Identifiant ou mot de passe incorrect.");
        } catch (IOException | RuntimeException ex) {
            erreur("Impossible de lire le fichier des comptes.");
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
