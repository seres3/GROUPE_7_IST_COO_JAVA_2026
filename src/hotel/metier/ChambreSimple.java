package hotel.metier;

public class ChambreSimple extends Chambre {
    public ChambreSimple(String numero) { super(numero); }

    @Override public String getType() { return "Simple"; }
    @Override public double getPrixParNuit() { return 15000; }
}