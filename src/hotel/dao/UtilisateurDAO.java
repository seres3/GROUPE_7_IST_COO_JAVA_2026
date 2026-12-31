package hotel.dao;

import hotel.metier.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class UtilisateurDAO {
    private final Path fichier = Paths.get("data", "utilisateurs.csv");

    public List<Utilisateur> charger() throws IOException {
        // Premier lancement : création des comptes de test
        if (!Files.exists(fichier)) {
            if (fichier.getParent() != null) {
                Files.createDirectories(fichier.getParent());
            }
            Files.write(fichier, Arrays.asList(
                    "reception;1234;RECEPTIONNISTE",
                    "responsable;1234;RESPONSABLE"), StandardCharsets.UTF_8);
        }

        List<Utilisateur> liste = new ArrayList<>();
        List<String> lignes = Files.readAllLines(fichier, StandardCharsets.UTF_8);
        int numeroLigne = 0;
        for (String ligne : lignes) {
            numeroLigne++;
            if (ligne.trim().isEmpty()) {
                continue;
            }
            String[] p = ligne.split(";", -1);
            if (p.length != 3) {
                throw new IOException("Ligne " + numeroLigne + " mal formée dans " + fichier
                        + " : 3 champs attendus (login;motDePasse;role).");
            }
            String login = p[0].trim();
            String motDePasse = p[1].trim();
            String roleTexte = p[2].trim();
            if (login.isEmpty() || motDePasse.isEmpty() || roleTexte.isEmpty()) {
                throw new IOException("Ligne " + numeroLigne + " incomplète dans " + fichier
                        + " : tous les champs doivent être renseignés.");
            }
            Role role;
            try {
                role = Role.valueOf(roleTexte);
            } catch (IllegalArgumentException e) {
                throw new IOException("Rôle invalide à la ligne " + numeroLigne + " dans " + fichier
                        + " : \"" + roleTexte + "\".", e);
            }
            liste.add(new Utilisateur(login, motDePasse, role));
        }
        return liste;
    }
}
