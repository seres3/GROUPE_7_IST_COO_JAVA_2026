package hotel.metier;

public class Suite extends Chambre {
    public Suite(String numero) { super(numero); }

    @Override public String getType() { return "Suite"; }
    @Override public double getPrixParNuit() { return 40000; }
}