package hotel.metier;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Facture {
    private String numero;
    private LocalDate dateEmission;
    private double montantTotal;
    private double acompteDeduit;
    private double montantNet;
    private Sejour sejour;

    public Facture(String numero, Sejour sejour) {
        Reservation r = sejour.getReservation();
        // Nuits réservées, ou davantage si le client part en retard
        long nuits = Math.max(r.calculerNuits(),
                ChronoUnit.DAYS.between(r.getDateDebut(), sejour.getDateDepart()));
        this.numero = numero;
        this.dateEmission = sejour.getDateDepart();
        this.montantTotal = nuits * r.getChambre().getPrixParNuit();
        this.acompteDeduit = r.getAcompteVerse();
        this.montantNet = calculerMontantNet();
        this.sejour = sejour;
    }

    public double calculerMontantNet() { return montantTotal - acompteDeduit; }

    public String getNumero() { return numero; }
    public LocalDate getDateEmission() { return dateEmission; }
    public double getMontantTotal() { return montantTotal; }
    public double getAcompteDeduit() { return acompteDeduit; }
    public double getMontantNet() { return montantNet; }
    public Sejour getSejour() { return sejour; }
}