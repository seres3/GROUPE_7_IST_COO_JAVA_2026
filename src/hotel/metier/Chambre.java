package hotel.metier;

public abstract class Chambre {
    private String numero;
    private EtatChambre etat = EtatChambre.DISPONIBLE;

    public Chambre(String numero) {
        this.numero = numero;
    }

    public abstract String getType();
    public abstract double getPrixParNuit();

    public void changerEtat(EtatChambre etat) {
        this.etat = etat;
    }

    public String getNumero() { return numero; }
    public EtatChambre getEtat() { return etat; }
}