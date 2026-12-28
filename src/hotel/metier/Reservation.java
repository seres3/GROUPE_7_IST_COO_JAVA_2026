package hotel.metier;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private String id;
    private Client client;
    private Chambre chambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private double acompteVerse;
    private StatutReservation statut = StatutReservation.CONFIRMEE;

    public Reservation(String id, Client client, Chambre chambre,
                       LocalDate dateDebut, LocalDate dateFin, double acompteVerse) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit suivre la date de début.");
        }
        this.id = id;
        this.client = client;
        this.chambre = chambre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.acompteVerse = acompteVerse;
    }

    public long calculerNuits() {
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    public double calculerMontantEstime() {
        return calculerNuits() * chambre.getPrixParNuit();
    }

    // Règle 3 : au moins 30 % du montant estimé
    public boolean verifierAcompteMinimum() {
        return acompteVerse >= calculerMontantEstime() * 0.30;
    }

    // Règle 1 : le jour du départ reste libre pour une nouvelle arrivée
    public boolean chevauche(LocalDate debut, LocalDate fin) {
        return debut.isBefore(dateFin) && fin.isAfter(dateDebut);
    }

    public String getId() { return id; }
    public Client getClient() { return client; }
    public Chambre getChambre() { return chambre; }
    public LocalDate getDateDebut() { return dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public double getAcompteVerse() { return acompteVerse; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
}