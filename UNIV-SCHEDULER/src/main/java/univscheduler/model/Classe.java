package univscheduler.model;

public class Classe {
    private int id;
    private String nom, filiere;
    private int niveau;

    public Classe() {}
    public Classe(int id, String nom, String filiere, int niveau) {
        this.id = id; this.nom = nom; this.filiere = filiere; this.niveau = niveau;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String n) { this.nom = n; }
    public String getFiliere() { return filiere; }
    public void setFiliere(String f) { this.filiere = f; }
    public int getNiveau() { return niveau; }
    public void setNiveau(int n) { this.niveau = n; }

    @Override public String toString() { return nom + " - " + filiere + " L" + niveau; }
}
