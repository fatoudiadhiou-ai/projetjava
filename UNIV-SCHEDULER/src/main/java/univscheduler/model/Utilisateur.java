package univscheduler.model;

public class Utilisateur {
    private int id;
    private String nom, prenom, email, motDePasse, role;

    public Utilisateur() {}
    public Utilisateur(int id, String nom, String prenom, String email, String role) {
        this.id = id; this.nom = nom; this.prenom = prenom;
        this.email = email; this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String mdp) { this.motDePasse = mdp; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNomComplet() { return prenom + " " + nom; }

    @Override public String toString() { return getNomComplet(); }
}
