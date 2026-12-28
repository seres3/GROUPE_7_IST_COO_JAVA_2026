package hotel.dao;

import hotel.metier.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class ChambreDAO {
    private final Path fichier = Paths.get("data", "chambres.csv");

    public static Chambre creer(String type, String numero) {
        if (type.equals("Simple")) return new ChambreSimple(numero);
        if (type.equals("Double")) return new ChambreDouble(numero);
        return new Suite(numero);
    }

    public List<Chambre> charger() throws IOException {
        List<Chambre> liste = new ArrayList<>();
        if (!Files.exists(fichier)) return liste;
        for (String ligne : Files.readAllLines(fichier)) {
            String[] p = ligne.split(";");
            Chambre c = creer(p[1], p[0]);
            c.changerEtat(EtatChambre.valueOf(p[2]));
            liste.add(c);
        }
        return liste;
    }

    public void sauvegarder(List<Chambre> liste) throws IOException {
        Files.createDirectories(fichier.getParent());
        List<String> lignes = new ArrayList<>();
        for (Chambre c : liste) {
            lignes.add(c.getNumero() + ";" + c.getType() + ";" + c.getEtat());
        }
        Files.write(fichier, lignes);
    }
}