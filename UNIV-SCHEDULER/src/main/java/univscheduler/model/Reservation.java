package univscheduler.model;

public class Reservation {
    private int id, salleId, utilisateurId;
    private String dateReservation, heureDebut, heureFin, motif, statut;
    private String salleNumero, utilisateurNom;

    public Reservation() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getSalleId() { return salleId; }
    public void setSalleId(int id) { this.salleId = id; }
    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int id) { this.utilisateurId = id; }
    public String getDateReservation() { return dateReservation; }
    public void setDateReservation(String d) { this.dateReservation = d; }
    public String getHeureDebut() { return heureDebut; }
    public void setHeureDebut(String h) { this.heureDebut = h; }
    public String getHeureFin() { return heureFin; }
    public void setHeureFin(String h) { this.heureFin = h; }
    public String getMotif() { return motif; }
    public void setMotif(String m) { this.motif = m; }
    public String getStatut() { return statut; }
    public void setStatut(String s) { this.statut = s; }
    public String getSalleNumero() { return salleNumero; }
    public void setSalleNumero(String n) { this.salleNumero = n; }
    public String getUtilisateurNom() { return utilisateurNom; }
    public void setUtilisateurNom(String n) { this.utilisateurNom = n; }
}
