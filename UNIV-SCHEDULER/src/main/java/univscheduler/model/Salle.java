package univscheduler.model;

import java.util.ArrayList;
import java.util.List;

public class Salle {
    private int id;
    private String numero, type;
    private int capacite, etage;
    private int batimentId;
    private String batimentNom;
    private List<String> equipements = new ArrayList<>();

    public Salle() {}
    public Salle(int id, String numero, int capacite, String type, int batimentId, int etage) {
        this.id = id; this.numero = numero; this.capacite = capacite;
        this.type = type; this.batimentId = batimentId; this.etage = etage;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String n) { this.numero = n; }
    public int getCapacite() { return capacite; }
    public void setCapacite(int c) { this.capacite = c; }
    public String getType() { return type; }
    public void setType(String t) { this.type = t; }
    public int getBatimentId() { return batimentId; }
    public void setBatimentId(int b) { this.batimentId = b; }
    public int getEtage() { return etage; }
    public void setEtage(int e) { this.etage = e; }
    public String getBatimentNom() { return batimentNom; }
    public void setBatimentNom(String n) { this.batimentNom = n; }
    public List<String> getEquipements() { return equipements; }
    public void setEquipements(List<String> e) { this.equipements = e; }

    public String getEquipementsString() {
        return equipements.isEmpty() ? "Aucun" : String.join(", ", equipements);
    }

    @Override public String toString() {
        return numero + " (" + type + " - " + capacite + " places" + (batimentNom!=null ? " - " + batimentNom : "") + ")";
    }
}
