package hotel.presentation;

import hotel.dao.*;
import hotel.metier.*;
import java.awt.BorderLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

public class PanneauSejours extends JPanel {
    private List<Chambre> chambres = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private List<Sejour> sejours = new ArrayList<>();
    private boolean lectureOk;
    private final JTextField recherche = new JTextField(12);
    private final DefaultTableModel modele = new DefaultTableModel(new String[]{
            "Id", "Client", "Chambre", "Arrivée", "Départ", "Statut", "État chambre"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    public PanneauSejours() {
        super(new BorderLayout());
        JPanel haut = new JPanel();
        ajouterBouton(haut, "Check-in", this::arriver);
        ajouterBouton(haut, "Check-out", this::partir);
        ajouterBouton(haut, "Voir la facture", this::voirFacture);
        ajouterBouton(haut, "Chambre nettoyée", this::nettoyer);
        haut.add(new JLabel("Rechercher :"));
        haut.add(recherche);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        recherche.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { afficher(); }
            public void removeUpdate(DocumentEvent e) { afficher(); }
            public void changedUpdate(DocumentEvent e) { afficher(); }
        });
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { recharger(); }
        });
        recharger();
    }

    private void ajouterBouton(JPanel panneau, String texte, Runnable action) {
        JButton bouton = new JButton(texte);
        bouton.addActionListener(e -> action.run());
        panneau.add(bouton);
    }

    private void recharger() {
        lectureOk = false;
        try {
            chambres = new ChambreDAO().charger();
            reservations = new ReservationDAO().charger(new ClientDAO().charger(), chambres);
            sejours = new SejourDAO().charger(reservations);
            lectureOk = true;
        } catch (IOException | RuntimeException ex) {
            message("Impossible de lire les données.");
        }
        afficher();
    }

    private Reservation selection() {
        int ligne = table.getSelectedRow();
        if (lectureOk && ligne >= 0) {
            for (Reservation r : reservations) {
                if (r.getId().equals(modele.getValueAt(ligne, 0))) return r;
            }
        }
        message("Sélectionnez une réservation.");
        return null;
    }

    private void arriver() {
        Reservation r = selection();
        if (r == null) return;
        LocalDate jour = LocalDate.now();
        if (r.getStatut() != StatutReservation.CONFIRMEE
                || jour.isBefore(r.getDateDebut()) || !jour.isBefore(r.getDateFin())) {
            message("Check-in possible seulement pour une réservation confirmée, aux dates prévues.");
            return;
        }
        if (r.getChambre().getEtat() != EtatChambre.DISPONIBLE) {
            message("La chambre n'est pas encore disponible.");
            return;
        }
        Sejour s = new Sejour(String.valueOf(sejours.size() + 1), r);
        s.enregistrerArrivee();
        sejours.add(s);
        r.setStatut(StatutReservation.EN_COURS);
        r.getChambre().changerEtat(EtatChambre.OCCUPEE);
        sauvegarder();
    }

    private void partir() {
        Reservation r = selection();
        if (r == null) return;
        if (r.getStatut() != StatutReservation.EN_COURS) {
            message("Ce client n'a pas de séjour en cours.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Confirmer le départ ?", "Check-out",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        for (Sejour s : sejours) {
            if (s.getReservation() != r) continue;
            s.enregistrerDepart(LocalDate.now());
            try {
                FactureDAO dao = new FactureDAO();
                dao.ajouter(new Facture(dao.prochainNumero(), s), r.getId());
            } catch (IOException ex) {
                message("La facture n'a pas pu être enregistrée.");
                return;
            }
            r.setStatut(StatutReservation.TERMINEE);
            r.getChambre().changerEtat(EtatChambre.A_NETTOYER);
            sauvegarder();
            montrerFacture(r);
            return;
        }
        message("Séjour introuvable.");
    }

    private void voirFacture() {
        Reservation r = selection();
        if (r != null) montrerFacture(r);
    }

    private void montrerFacture(Reservation r) {
        try {
            String[] f = new FactureDAO().chercher(r.getId());
            if (f == null) {
                message("Aucune facture pour cette réservation.");
                return;
            }
            JTextArea texte = new JTextArea("FACTURE " + f[0] + "\nDate : " + f[2]
                    + "\nClient : " + r.getClient().getNomComplet()
                    + "\nChambre : " + r.getChambre().getNumero() + " (" + r.getChambre().getType() + ")"
                    + "\nMontant total : " + f[3] + " FCFA"
                    + "\nAcompte déduit : " + f[4] + " FCFA"
                    + "\nNet à payer : " + f[5] + " FCFA");
            texte.setEditable(false);
            JOptionPane.showMessageDialog(this, texte, "Facture", JOptionPane.PLAIN_MESSAGE);
        } catch (IOException ex) {
            message("Impossible de lire la facture.");
        }
    }

    private void nettoyer() {
        Reservation r = selection();
        if (r == null) return;
        if (r.getChambre().getEtat() != EtatChambre.A_NETTOYER) {
            message("Cette chambre n'est pas à nettoyer.");
            return;
        }
        r.getChambre().changerEtat(EtatChambre.DISPONIBLE);
        sauvegarder();
    }

    private void sauvegarder() {
        try {
            new ReservationDAO().sauvegarder(reservations);
            new ChambreDAO().sauvegarder(chambres);
            new SejourDAO().sauvegarder(sejours);
        } catch (IOException ex) {
            message("La sauvegarde a échoué.");
        }
        afficher();
    }

    private void afficher() {
        String filtre = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Reservation r : reservations) {
            String texte = (r.getClient().getNomComplet() + " " + r.getChambre().getNumero()
                    + " " + r.getStatut()).toLowerCase();
            if (texte.contains(filtre)) {
                modele.addRow(new Object[]{r.getId(), r.getClient().getNomComplet(),
                        r.getChambre().getNumero(), r.getDateDebut(), r.getDateFin(),
                        r.getStatut(), r.getChambre().getEtat()});
            }
        }
    }

    private void message(String texte) {
        JOptionPane.showMessageDialog(this, texte);
    }
}