package hotel.metier;

public class Client {
    private String id;
    private String nom;
    private String prenom;
    private String telephone;
    private String pieceIdentite;

    public Client(String id, String nom, String prenom, String telephone, String pieceIdentite) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.pieceIdentite = pieceIdentite;
    }

    public String getNomComplet() { return nom + " " + prenom; }
    public String getId() { return id; }
    public String getTelephone() { return telephone; }
    public String getPieceIdentite() { return pieceIdentite; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
}