package hotel.dao;

import hotel.metier.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class SejourDAO {
    private final Path fichier = Paths.get("data", "sejours.csv");

    public List<Sejour> charger(List<Reservation> reservations) throws IOException {
        List<Sejour> liste = new ArrayList<>();
        if (!Files.exists(fichier)) return liste;
        for (String ligne : Files.readAllLines(fichier)) {
            String[] p = ligne.split(";");
            Reservation r = reservations.stream()
                    .filter(x -> x.getId().equals(p[1])).findFirst().get();
            Sejour s = new Sejour(p[0], r);
            s.enregistrerArrivee(LocalDate.parse(p[2]));
            if (!p[3].equals("-")) s.enregistrerDepart(LocalDate.parse(p[3]));
            liste.add(s);
        }
        return liste;
    }

    public void sauvegarder(List<Sejour> liste) throws IOException {
        Files.createDirectories(fichier.getParent());
        List<String> lignes = new ArrayList<>();
        for (Sejour s : liste) {
            lignes.add(s.getId() + ";" + s.getReservation().getId() + ";" + s.getDateArrivee()
                    + ";" + (s.getDateDepart() == null ? "-" : s.getDateDepart()));
        }
        Files.write(fichier, lignes);
    }
}