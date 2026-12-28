package hotel.presentation;

import hotel.dao.ClientDAO;
import hotel.metier.Client;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

public class PanneauClients extends JPanel {
    private final ClientDAO dao = new ClientDAO();
    private List<Client> clients = new ArrayList<>();
    private final JTextField nom = new JTextField();
    private final JTextField prenom = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField piece = new JTextField();
    private final JTextField recherche = new JTextField();
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Id", "Nom", "Prénom", "Téléphone", "Pièce d'identité"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    public PanneauClients() {
        super(new BorderLayout());
        JPanel haut = new JPanel(new GridLayout(0, 2, 5, 5));
        haut.add(new JLabel("Nom :"));            haut.add(nom);
        haut.add(new JLabel("Prénom :"));         haut.add(prenom);
        haut.add(new JLabel("Téléphone :"));      haut.add(telephone);
        haut.add(new JLabel("Pièce d'identité :")); haut.add(piece);
        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier la sélection");
        haut.add(ajouter);                        haut.add(modifier);
        haut.add(new JLabel("Rechercher :"));     haut.add(recherche);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        ajouter.addActionListener(e -> enregistrer(-1));
        modifier.addActionListener(e -> {
            int i = indexSelectionne();
            if (i < 0) erreur("Sélectionnez d'abord un client.");
            else enregistrer(i);
        });
        table.getSelectionModel().addListSelectionListener(e -> remplirChamps());
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { afficher(); }
            public void removeUpdate(DocumentEvent e) { afficher(); }
            public void changedUpdate(DocumentEvent e) { afficher(); }
        });

        try {
            clients = dao.charger();
        } catch (IOException | RuntimeException ex) {
            erreur("Impossible de lire le fichier des clients.");
            ajouter.setEnabled(false);
            modifier.setEnabled(false);
        }
        afficher();
    }

    // index = -1 pour un nouveau client
    private void enregistrer(int index) {
        String n = nom.getText().trim(), p = prenom.getText().trim();
        String t = telephone.getText().trim(), pi = piece.getText().trim();
        if (n.isEmpty() || p.isEmpty() || t.isEmpty() || pi.isEmpty()) {
            erreur("Tous les champs sont obligatoires.");
            return;
        }
        if ((n + p + pi).contains(";")) {
            erreur("Le caractère ; est interdit.");
            return;
        }
        if (!t.matches("\\+?[0-9 ]{8,20}")) {
            erreur("Numéro de téléphone invalide.");
            return;
        }
        if (index < 0) {
            int max = 0;
            for (Client c : clients) max = Math.max(max, Integer.parseInt(c.getId()));
            clients.add(new Client(String.valueOf(max + 1), n, p, t, pi));
        } else {
            clients.set(index, new Client(clients.get(index).getId(), n, p, t, pi));
        }
        try {
            dao.sauvegarder(clients);
        } catch (IOException ex) {
            erreur("La sauvegarde a échoué.");
        }
        nom.setText("");
        prenom.setText("");
        telephone.setText("");
        piece.setText("");
        afficher();
    }

    private int indexSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) return -1;
        Object id = modele.getValueAt(ligne, 0);
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getId().equals(id)) return i;
        }
        return -1;
    }

    private void remplirChamps() {
        int i = indexSelectionne();
        if (i < 0) return;
        Client c = clients.get(i);
        nom.setText(c.getNom());
        prenom.setText(c.getPrenom());
        telephone.setText(c.getTelephone());
        piece.setText(c.getPieceIdentite());
    }

    private void afficher() {
        String filtre = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Client c : clients) {
            String texte = (c.getNomComplet() + " " + c.getTelephone() + " "
                    + c.getPieceIdentite()).toLowerCase();
            if (texte.contains(filtre)) {
                modele.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(),
                        c.getTelephone(), c.getPieceIdentite()});
            }
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}