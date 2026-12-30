package hotel.presentation;

import hotel.dao.ChambreDAO;
import hotel.metier.*;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanneauStatistiques extends JPanel {
    private final JLabel occupation = new JLabel("", SwingConstants.CENTER);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"Mois", "Recettes (FCFA)"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };

    public PanneauStatistiques() {
        super(new BorderLayout());
        add(occupation, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { actualiser(); }
        });
        actualiser();
    }

    private void actualiser() {
        modele.setRowCount(0);
        try {
            // Taux d'occupation actuel
            List<Chambre> chambres = new ChambreDAO().charger();
            int occupees = 0;
            for (Chambre c : chambres) {
                if (c.getEtat() == EtatChambre.OCCUPEE) occupees++;
            }
            double taux = chambres.isEmpty() ? 0 : 100.0 * occupees / chambres.size();
            occupation.setText(String.format("Taux d'occupation actuel : %.1f %% (%d sur %d)",
                    taux, occupees, chambres.size()));

            // Recettes : montant total des factures, regroupé par mois
            Map<String, Double> recettes = new TreeMap<>();
            Path fichier = Paths.get("data", "factures.csv");
            if (Files.exists(fichier)) {
                for (String ligne : Files.readAllLines(fichier)) {
                    String[] p = ligne.split(";");
                    String mois = p[2].substring(0, 7);
                    recettes.merge(mois, Double.parseDouble(p[3]), Double::sum);
                }
            }
            for (Map.Entry<String, Double> e : recettes.entrySet()) {
                modele.addRow(new Object[]{e.getKey(), Math.round(e.getValue())});
            }
        } catch (IOException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Impossible de lire les données.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
