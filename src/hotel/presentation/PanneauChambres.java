package hotel.presentation;

import hotel.dao.ChambreDAO;
import hotel.metier.Chambre;
import java.awt.BorderLayout;
import java.io.IOException;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

public class PanneauChambres extends JPanel {
    private final ChambreDAO dao = new ChambreDAO();
    private List<Chambre> chambres = new ArrayList<>();
    private final JTextField numero = new JTextField(6);
    private final JTextField recherche = new JTextField(10);
    private final JComboBox<String> type = new JComboBox<>(new String[]{"Simple", "Double", "Suite"});
    private final DefaultTableModel modele =
            new DefaultTableModel(new String[]{"Numéro", "Type", "Prix (FCFA)", "État"}, 0) {
                @Override public boolean isCellEditable(int l, int c) { return false; }
            };
    private final JTable table = new JTable(modele);

    public PanneauChambres() {
        super(new BorderLayout());
        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier le type");
        JButton supprimer = new JButton("Supprimer");

        JPanel haut = new JPanel();
        haut.add(new JLabel("Numéro :"));
        haut.add(numero);
        haut.add(type);
        haut.add(ajouter);
        haut.add(modifier);
        haut.add(supprimer);
        haut.add(new JLabel("Rechercher :"));
        haut.add(recherche);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        ajouter.addActionListener(e -> ajouter());
        modifier.addActionListener(e -> modifier());
        supprimer.addActionListener(e -> supprimer());
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { afficher(); }
            public void removeUpdate(DocumentEvent e) { afficher(); }
            public void changedUpdate(DocumentEvent e) { afficher(); }
        });

        try {
            chambres = dao.charger();
        } catch (IOException | RuntimeException ex) {
            erreur("Impossible de lire le fichier des chambres.");
            ajouter.setEnabled(false);
            modifier.setEnabled(false);
            supprimer.setEnabled(false);
        }
        afficher();
    }

    private void ajouter() {
        String n = numero.getText().trim();
        if (!n.matches("[1-9]\\d*")) {
            erreur("Le numéro doit contenir uniquement des chiffres.");
            return;
        }
        for (Chambre c : chambres) {
            if (c.getNumero().equals(n)) {
                erreur("Cette chambre existe déjà.");
                return;
            }
        }
        chambres.add(ChambreDAO.creer((String) type.getSelectedItem(), n));
        numero.setText("");
        enregistrer();
    }

    private void modifier() {
        int i = indexSelectionne();
        if (i < 0) return;
        try {
            if (new hotel.dao.ReservationDAO().chambreUtilisee(chambres.get(i).getNumero())) {
        erreur("Cette chambre a des réservations.");
        return;
            }
        } catch (IOException ex) {
            erreur("Impossible de vérifier les réservations.");
            return;
        }
        Chambre ancienne = chambres.get(i);
        Chambre nouvelle = ChambreDAO.creer((String) type.getSelectedItem(), ancienne.getNumero());
        nouvelle.changerEtat(ancienne.getEtat());
        chambres.set(i, nouvelle);
        enregistrer();
    }

    private void supprimer() {
        int i = indexSelectionne();
        if (i < 0) return;
        try {
            if (new hotel.dao.ReservationDAO().chambreUtilisee(chambres.get(i).getNumero())) {
                erreur("Cette chambre a des réservations.");
                return;
            }
        } catch (IOException ex) {
            erreur("Impossible de vérifier les réservations.");
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer cette chambre ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            chambres.remove(i);
            enregistrer();
        }
    }

    private int indexSelectionne() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            erreur("Sélectionnez d'abord une chambre.");
            return -1;
        }
        Object n = modele.getValueAt(ligne, 0);
        for (int i = 0; i < chambres.size(); i++) {
            if (chambres.get(i).getNumero().equals(n)) return i;
        }
        return -1;
    }

    private void enregistrer() {
        try {
            dao.sauvegarder(chambres);
        } catch (IOException ex) {
            erreur("La sauvegarde a échoué.");
        }
        afficher();
    }

    private void afficher() {
        String filtre = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Chambre c : chambres) {
            String texte = (c.getNumero() + " " + c.getType() + " " + c.getEtat()).toLowerCase();
            if (texte.contains(filtre)) {
                modele.addRow(new Object[]{c.getNumero(), c.getType(), (int) c.getPrixParNuit(), c.getEtat()});
            }
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}