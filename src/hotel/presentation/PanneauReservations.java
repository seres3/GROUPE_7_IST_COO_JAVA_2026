package hotel.presentation;

import hotel.dao.*;
import hotel.metier.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

public class PanneauReservations extends JPanel {
    private final ReservationDAO dao = new ReservationDAO();
    private List<Client> clients = new ArrayList<>();
    private List<Chambre> chambres = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private final List<Chambre> libres = new ArrayList<>();
    private boolean lectureOk;

    private final JComboBox<String> choixClient = new JComboBox<>();
    private final JComboBox<String> choixChambre = new JComboBox<>();
    private final JTextField debut = new JTextField(LocalDate.now().toString());
    private final JTextField fin = new JTextField(LocalDate.now().plusDays(1).toString());
    private final JTextField acompte = new JTextField();
    private final JTextField recherche = new JTextField();
    private final DefaultTableModel modele = new DefaultTableModel(new String[]{
            "Id", "Client", "Chambre", "Arrivée", "Départ", "Montant", "Acompte", "Statut"}, 0) {
        @Override public boolean isCellEditable(int l, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    public PanneauReservations() {
        super(new BorderLayout());
        JButton chercher = new JButton("Chambres disponibles");
        JButton reserver = new JButton("Réserver");
        JButton annuler = new JButton("Annuler la sélection");

        JPanel haut = new JPanel(new GridLayout(0, 2, 5, 5));
        haut.add(new JLabel("Client :"));                  haut.add(choixClient);
        haut.add(new JLabel("Arrivée (AAAA-MM-JJ) :"));    haut.add(debut);
        haut.add(new JLabel("Départ (AAAA-MM-JJ) :"));     haut.add(fin);
        haut.add(chercher);                                haut.add(choixChambre);
        haut.add(new JLabel("Acompte (FCFA) :"));          haut.add(acompte);
        haut.add(reserver);                                haut.add(annuler);
        haut.add(new JLabel("Rechercher :"));              haut.add(recherche);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        chercher.addActionListener(e -> chercherChambres());
        reserver.addActionListener(e -> reserver());
        annuler.addActionListener(e -> annuler());
        recherche.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { afficher(); }
            public void removeUpdate(DocumentEvent e) { afficher(); }
            public void changedUpdate(DocumentEvent e) { afficher(); }
        });
        // Recharge les données à chaque retour sur l'onglet
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { recharger(); }
        });
        recharger();
    }

    private void recharger() {
        lectureOk = false;
        try {
            clients = new ClientDAO().charger();
            chambres = new ChambreDAO().charger();
            reservations = dao.charger(clients, chambres);
            lectureOk = true;
        } catch (IOException | RuntimeException ex) {
            erreur("Impossible de lire les données.");
        }
        choixClient.removeAllItems();
        for (Client c : clients) choixClient.addItem(c.getId() + " - " + c.getNomComplet());
        libres.clear();
        choixChambre.removeAllItems();
        afficher();
    }

    // Retourne {arrivée, départ}, ou null si la saisie est fausse
    private LocalDate[] lireDates() {
        try {
            LocalDate d = LocalDate.parse(debut.getText().trim());
            LocalDate f = LocalDate.parse(fin.getText().trim());
            if (d.isBefore(LocalDate.now()) || !f.isAfter(d)) {
                erreur("L'arrivée ne doit pas être passée et le départ doit la suivre.");
                return null;
            }
            return new LocalDate[]{d, f};
        } catch (DateTimeParseException ex) {
            erreur("Date invalide. Format attendu : AAAA-MM-JJ.");
            return null;
        }
    }

    private boolean estLibre(Chambre chambre, LocalDate d, LocalDate f) {
        for (Reservation r : reservations) {
            boolean active = r.getStatut() == StatutReservation.CONFIRMEE
                    || r.getStatut() == StatutReservation.EN_COURS;
            if (active && r.getChambre().getNumero().equals(chambre.getNumero())
                    && r.chevauche(d, f)) return false;
        }
        return true;
    }

    private void chercherChambres() {
        LocalDate[] dates = lireDates();
        if (dates == null) return;
        libres.clear();
        choixChambre.removeAllItems();
        for (Chambre c : chambres) {
            if (estLibre(c, dates[0], dates[1])) {
                libres.add(c);
                choixChambre.addItem(c.getNumero() + " - " + c.getType() + " - "
                        + (int) c.getPrixParNuit() + " FCFA");
            }
        }
        if (libres.isEmpty()) erreur("Aucune chambre disponible sur cette période.");
    }

    private void reserver() {
        if (!lectureOk) { erreur("Données illisibles : réservation impossible."); return; }
        LocalDate[] dates = lireDates();
        if (dates == null) return;
        int ic = choixClient.getSelectedIndex(), ich = choixChambre.getSelectedIndex();
        if (ic < 0 || ich < 0) { erreur("Choisissez un client et une chambre disponible."); return; }
        if (!estLibre(libres.get(ich), dates[0], dates[1])) {
            erreur("Cette chambre n'est pas libre à ces dates.");
            return;
        }
        double montant;
        try {
            montant = Double.parseDouble(acompte.getText().trim());
        } catch (NumberFormatException ex) {
            erreur("L'acompte doit être un nombre.");
            return;
        }
        int max = 0;
        for (Reservation r : reservations) max = Math.max(max, Integer.parseInt(r.getId()));
        Reservation r = new Reservation(String.valueOf(max + 1), clients.get(ic), libres.get(ich),
                dates[0], dates[1], montant);
        if (!r.verifierAcompteMinimum() || montant > r.calculerMontantEstime()) {
            erreur("L'acompte doit être compris entre "
                    + (int) Math.ceil(r.calculerMontantEstime() * 0.30) + " et "
                    + (int) r.calculerMontantEstime() + " FCFA.");
            return;
        }
        reservations.add(r);
        sauvegarder();
        acompte.setText("");
        libres.clear();
        choixChambre.removeAllItems();
    }

    private void annuler() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { erreur("Sélectionnez une réservation."); return; }
        for (Reservation r : reservations) {
            if (r.getId().equals(modele.getValueAt(ligne, 0))) {
                if (r.getStatut() != StatutReservation.CONFIRMEE) {
                    erreur("Seule une réservation confirmée peut être annulée.");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Annuler cette réservation ?", "Confirmation",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                r.setStatut(StatutReservation.ANNULEE);
                sauvegarder();
                return;
            }
        }
    }

    private void sauvegarder() {
        try {
            dao.sauvegarder(reservations);
        } catch (IOException ex) {
            erreur("La sauvegarde a échoué.");
        }
        afficher();
    }

    private void afficher() {
        String filtre = recherche.getText().trim().toLowerCase();
        modele.setRowCount(0);
        for (Reservation r : reservations) {
            String texte = (r.getClient().getNomComplet() + " " + r.getChambre().getNumero() + " "
                    + r.getStatut()).toLowerCase();
            if (texte.contains(filtre)) {
                modele.addRow(new Object[]{r.getId(), r.getClient().getNomComplet(),
                        r.getChambre().getNumero(), r.getDateDebut(), r.getDateFin(),
                        (int) r.calculerMontantEstime(), (int) r.getAcompteVerse(), r.getStatut()});
            }
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}