package hotel.dao;

import hotel.metier.Facture;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class FactureDAO {
    private final Path fichier = Paths.get("data", "factures.csv");

    private List<String> lire() throws IOException {
        return Files.exists(fichier) ? Files.readAllLines(fichier) : new ArrayList<>();
    }

    public String prochainNumero() throws IOException {
        return "F" + (lire().size() + 1);
    }

    public void ajouter(Facture f, String idReservation) throws IOException {
        List<String> lignes = lire();
        lignes.add(f.getNumero() + ";" + idReservation + ";" + f.getDateEmission() + ";"
                + f.getMontantTotal() + ";" + f.getAcompteDeduit() + ";" + f.getMontantNet());
        Files.createDirectories(fichier.getParent());
        Files.write(fichier, lignes);
    }

    public String[] chercher(String idReservation) throws IOException {
        for (String ligne : lire()) {
            String[] p = ligne.split(";");
            if (p[1].equals(idReservation)) return p;
        }
        return null;
    }
}