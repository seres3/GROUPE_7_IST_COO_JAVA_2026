package hotel.presentation;

import hotel.dao.*;
import hotel.metier.*;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanneauPlanning extends JPanel {
    private final JTextField debut = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField fin = new JTextField(LocalDate.now().plusDays(7).toString(), 10);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Chambre", "Client", "Arrivée", "Départ", "Statut"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };

    public PanneauPlanning() {
        super(new BorderLayout());
        JButton afficher = new JButton("Afficher");
        JPanel haut = new JPanel();
        haut.add(new JLabel("Du (AAAA-MM-JJ) :"));
        haut.add(debut);
        haut.add(new JLabel("Au :"));
        haut.add(fin);
        haut.add(afficher);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);

        afficher.addActionListener(e -> afficher());
        // Actualise le tableau à chaque retour sur l'onglet
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { afficher(); }
        });
        afficher();
    }

    private void afficher() {
        modele.setRowCount(0);
        LocalDate d, f;
        try {
            d = LocalDate.parse(debut.getText().trim());
            f = LocalDate.parse(fin.getText().trim());
        } catch (DateTimeParseException ex) {
            erreur("Date invalide. Format attendu : AAAA-MM-JJ.");
            return;
        }
        if (!f.isAfter(d)) {
            erreur("La date de fin doit suivre la date de début.");
            return;
        }
        try {
            for (Reservation r : new ReservationDAO().charger(
                    new ClientDAO().charger(), new ChambreDAO().charger())) {
                if (r.getStatut() != StatutReservation.ANNULEE && r.chevauche(d, f)) {
                    modele.addRow(new Object[]{r.getChambre().getNumero(),
                            r.getClient().getNomComplet(), r.getDateDebut(),
                            r.getDateFin(), r.getStatut()});
                }
            }
        } catch (IOException | RuntimeException ex) {
            erreur("Impossible de lire les données.");
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
