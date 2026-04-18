package univscheduler.model;

public class Batiment {
    private int id;
    private String nom, localisation;
    private int nbEtages;

    public Batiment() {}
    public Batiment(int id, String nom, String localisation, int nbEtages) {
        this.id = id; this.nom = nom; this.localisation = localisation; this.nbEtages = nbEtages;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getLocalisation() { return localisation; }
    public void setLocalisation(String loc) { this.localisation = loc; }
    public int getNbEtages() { return nbEtages; }
    public void setNbEtages(int n) { this.nbEtages = n; }

    @Override public String toString() { return nom; }
}
