package hotel.metier;

public class ChambreDouble extends Chambre {
    public ChambreDouble(String numero) { super(numero); }

    @Override public String getType() { return "Double"; }
    @Override public double getPrixParNuit() { return 25000; }
}