package hotel.dao;

import hotel.metier.Client;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class ClientDAO {
    private final Path fichier = Paths.get("data", "clients.csv");

    public List<Client> charger() throws IOException {
        List<Client> liste = new ArrayList<>();
        if (!Files.exists(fichier)) return liste;
        for (String ligne : Files.readAllLines(fichier)) {
            String[] p = ligne.split(";");
            liste.add(new Client(p[0], p[1], p[2], p[3], p[4]));
        }
        return liste;
    }

    public void sauvegarder(List<Client> liste) throws IOException {
        Files.createDirectories(fichier.getParent());
        List<String> lignes = new ArrayList<>();
        for (Client c : liste) {
            lignes.add(String.join(";", c.getId(), c.getNom(), c.getPrenom(),
                    c.getTelephone(), c.getPieceIdentite()));
        }
        Files.write(fichier, lignes);
    }
}