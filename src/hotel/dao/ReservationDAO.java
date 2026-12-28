package hotel.dao;

import hotel.metier.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class ReservationDAO {
    private final Path fichier = Paths.get("data", "reservations.csv");

    public List<Reservation> charger(List<Client> clients, List<Chambre> chambres) throws IOException {
        List<Reservation> liste = new ArrayList<>();
        if (!Files.exists(fichier)) return liste;
        for (String ligne : Files.readAllLines(fichier)) {
            String[] p = ligne.split(";");
            Client client = clients.stream().filter(c -> c.getId().equals(p[1])).findFirst().get();
            Chambre chambre = chambres.stream().filter(c -> c.getNumero().equals(p[2])).findFirst().get();
            Reservation r = new Reservation(p[0], client, chambre,
                    LocalDate.parse(p[3]), LocalDate.parse(p[4]), Double.parseDouble(p[5]));
            r.setStatut(StatutReservation.valueOf(p[6]));
            liste.add(r);
        }
        return liste;
    }

    public void sauvegarder(List<Reservation> liste) throws IOException {
        Files.createDirectories(fichier.getParent());
        List<String> lignes = new ArrayList<>();
        for (Reservation r : liste) {
            lignes.add(String.join(";", r.getId(), r.getClient().getId(), r.getChambre().getNumero(),
                    r.getDateDebut().toString(), r.getDateFin().toString(),
                    String.valueOf(r.getAcompteVerse()), r.getStatut().name()));
        }
        Files.write(fichier, lignes);
    }

    public boolean chambreUtilisee(String numero) throws IOException {
        if (!Files.exists(fichier)) return false;
        return Files.readAllLines(fichier).stream().anyMatch(l -> l.split(";")[2].equals(numero));
    }
}