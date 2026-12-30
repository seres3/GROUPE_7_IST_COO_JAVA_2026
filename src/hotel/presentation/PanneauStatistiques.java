package hotel.presentation;

import hotel.dao.ChambreDAO;
import java.awt.BorderLayout;
import java.nio.file.*;
import java.util.TreeMap;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanneauStatistiques extends JPanel {
    public PanneauStatistiques() {
        super(new BorderLayout());
        JLabel taux = new JLabel();
        DefaultTableModel modele = new DefaultTableModel(new String[]{"Mois", "Recettes"}, 0);
        add(taux, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modele)), BorderLayout.CENTER);
        try {
            int total = 0, occupees = 0;
            for (var c : new ChambreDAO().charger()) {
                total++;
                if (String.valueOf(c.getEtat()).equals("OCCUPEE")) occupees++;
            }
            taux.setText("Taux d'occupation : " + (total == 0 ? 0 : occupees * 100 / total) + " %");

            Path f = Path.of("data", "factures.csv");
            if (Files.exists(f)) {
                TreeMap<String, Double> mois = new TreeMap<>();
                for (String ligne : Files.readAllLines(f)) {
                    String[] p = ligne.split(";");
                    if (p.length > 3) mois.merge(p[2].substring(0, 7), Double.parseDouble(p[3]), Double::sum);
                }
                mois.forEach((m, v) -> modele.addRow(new Object[]{m, v.longValue()}));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }
}