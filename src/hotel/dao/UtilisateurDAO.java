package hotel.dao;

import hotel.metier.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class UtilisateurDAO {
    private final Path fichier = Paths.get("data", "utilisateurs.csv");

    public List<Utilisateur> charger() throws IOException {
        // Premier lancement : création des comptes de test
        if (!Files.exists(fichier)) {
            Files.createDirectories(fichier.getParent());
            Files.write(fichier, Arrays.asList(
                    "reception;1234;RECEPTIONNISTE",
                    "responsable;1234;RESPONSABLE"));
        }
        List<Utilisateur> liste = new ArrayList<>();
        for (String ligne : Files.readAllLines(fichier)) {
            String[] p = ligne.split(";");
            liste.add(new Utilisateur(p[0], p[1], Role.valueOf(p[2])));
        }
        return liste;
    }
}
