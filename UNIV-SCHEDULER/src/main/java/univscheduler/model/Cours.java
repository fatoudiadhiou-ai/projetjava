package univscheduler.model;

public class Cours {
    private int id;
    private String matiere, jour, heureDebut, typeCours;
    private int duree;
    private int enseignantId, classeId, salleId;
    private String enseignantNom, classeNom, salleNumero;

    public Cours() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatiere() { return matiere; }
    public void setMatiere(String m) { this.matiere = m; }
    public String getJour() { return jour; }
    public void setJour(String j) { this.jour = j; }
    public String getHeureDebut() { return heureDebut; }
    public void setHeureDebut(String h) { this.heureDebut = h; }
    public int getDuree() { return duree; }
    public void setDuree(int d) { this.duree = d; }
    public String getTypeCours() { return typeCours; }
    public void setTypeCours(String t) { this.typeCours = t; }
    public int getEnseignantId() { return enseignantId; }
    public void setEnseignantId(int id) { this.enseignantId = id; }
    public int getClasseId() { return classeId; }
    public void setClasseId(int id) { this.classeId = id; }
    public int getSalleId() { return salleId; }
    public void setSalleId(int id) { this.salleId = id; }
    public String getEnseignantNom() { return enseignantNom; }
    public void setEnseignantNom(String n) { this.enseignantNom = n; }
    public String getClasseNom() { return classeNom; }
    public void setClasseNom(String n) { this.classeNom = n; }
    public String getSalleNumero() { return salleNumero; }
    public void setSalleNumero(String n) { this.salleNumero = n; }

    public String getHeureFin() {
        try {
            String[] parts = heureDebut.split(":");
            int h = Integer.parseInt(parts[0]) + duree;
            int m = Integer.parseInt(parts[1]);
            return String.format("%02d:%02d", h, m);
        } catch (Exception e) { return "?"; }
    }

    @Override public String toString() {
        return matiere + " - " + jour + " " + heureDebut + " (" + duree + "h)";
    }
}
