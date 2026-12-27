package hotel.presentation;

import hotel.metier.*;
import java.awt.GridLayout;
import javax.swing.*;

public class FenetreConnexion extends JFrame {
    // Comptes de test, à déplacer ensuite dans la couche dao
    private final Utilisateur[] comptes = {
        new Utilisateur("reception", "1234", Role.RECEPTIONNISTE),
        new Utilisateur("responsable", "1234", Role.RESPONSABLE)
    };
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
        for (Utilisateur u : comptes) {
            if (u.getLogin().equals(login) && u.verifierMotDePasse(mdp)) {
                JOptionPane.showMessageDialog(this, "Bienvenue ! Rôle : " + u.getRole());
                return;
            }
        }
        JOptionPane.showMessageDialog(this, "Identifiant ou mot de passe incorrect.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}