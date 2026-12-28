package hotel.metier;

import java.time.LocalDate;

public class Sejour {
    private String id;
    private Reservation reservation;
    private LocalDate dateArrivee;
    private LocalDate dateDepart;

    public Sejour(String id, Reservation reservation) {
        this.id = id;
        this.reservation = reservation;
    }

    public void enregistrerArrivee() { enregistrerArrivee(LocalDate.now()); }
    public void enregistrerArrivee(LocalDate date) { dateArrivee = date; }
    public void enregistrerDepart(LocalDate date) { dateDepart = date; }

    public String getId() { return id; }
    public Reservation getReservation() { return reservation; }
    public LocalDate getDateArrivee() { return dateArrivee; }
    public LocalDate getDateDepart() { return dateDepart; }
}