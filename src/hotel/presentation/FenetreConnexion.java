package hotel.presentation;

import hotel.dao.UtilisateurDAO;
import hotel.metier.Utilisateur;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.IOException;
import java.util.List;
import javax.swing.*;

public class FenetreConnexion extends JFrame {
    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMdp = new JPasswordField();

    public FenetreConnexion() {
        super("Connexion");
        setIconImage(new ImageIcon("images/logo.png").getImage());

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 10, 10));
        formulaire.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formulaire.add(new JLabel("Identifiant :"));
        formulaire.add(champLogin);
        formulaire.add(new JLabel("Mot de passe :"));
        formulaire.add(champMdp);
        JButton bouton = new JButton("Se connecter");
        formulaire.add(new JLabel());
        formulaire.add(bouton);

        Image photo = new ImageIcon("images/hotel.jpg").getImage()
                .getScaledInstance(360, 240, Image.SCALE_SMOOTH);
        add(new JLabel(new ImageIcon(photo)), BorderLayout.NORTH);
        add(formulaire, BorderLayout.CENTER);

        bouton.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(bouton);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void connecter() {
        String login = champLogin.getText().trim();
        String mdp = new String(champMdp.getPassword());
        try {
            List<Utilisateur> utilisateurs = new UtilisateurDAO().charger();
            for (Utilisateur u : utilisateurs) {
                if (u.getLogin().equals(login) && u.verifierMotDePasse(mdp)) {
                    new FenetrePrincipale(u).setVisible(true);
                    dispose();
                    return;
                }
            }
            erreur("Identifiant ou mot de passe incorrect.");
        } catch (IOException ex) {
            erreur("Impossible de lire le fichier des comptes : " + ex.getMessage());
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}