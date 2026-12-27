package hotel.metier;

public class Utilisateur {
    private String login;
    private String motDePasse;
    private Role role;

    public Utilisateur(String login, String motDePasse, Role role) {
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public boolean verifierMotDePasse(String saisie) {
        return motDePasse.equals(saisie);
    }

    public String getLogin() { return login; }
    public Role getRole() { return role; }
}