package univscheduler.dao;

import univscheduler.model.Reservation;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    private Connection conn;

    public ReservationDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private static final String BASE_SQL = """
        SELECT r.*, s.numero as salle_numero,
               u.prenom||' '||u.nom as utilisateur_nom
        FROM reservations r
        LEFT JOIN salles s ON r.salle_id = s.id
        LEFT JOIN utilisateurs u ON r.utilisateur_id = u.id
        """;

    public List<Reservation> findAll() {
        List<Reservation> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(BASE_SQL + " ORDER BY r.date_reservation, r.heure_debut");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Reservation> findByUtilisateur(int userId) {
        List<Reservation> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(BASE_SQL + " WHERE r.utilisateur_id=? ORDER BY r.date_reservation DESC");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean hasConflitReservation(int salleId, String date, String debut, String fin, int excludeId) {
        try {
            PreparedStatement ps = conn.prepareStatement("""
                SELECT COUNT(*) FROM reservations
                WHERE salle_id=? AND date_reservation=? AND id!=? AND statut='CONFIRMEE'
                AND NOT (heure_fin <= ? OR heure_debut >= ?)""");
            ps.setInt(1, salleId); ps.setString(2, date); ps.setInt(3, excludeId);
            ps.setString(4, debut); ps.setString(5, fin);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean save(Reservation r) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO reservations(salle_id,utilisateur_id,date_reservation,heure_debut,heure_fin,motif,statut) VALUES(?,?,?,?,?,?,?)");
            ps.setInt(1, r.getSalleId()); ps.setInt(2, r.getUtilisateurId());
            ps.setString(3, r.getDateReservation()); ps.setString(4, r.getHeureDebut());
            ps.setString(5, r.getHeureFin()); ps.setString(6, r.getMotif());
            ps.setString(7, r.getStatut() != null ? r.getStatut() : "CONFIRMEE");
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean updateStatut(int id, String statut) {
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE reservations SET statut=? WHERE id=?");
            ps.setString(1, statut); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM reservations WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int countAll() {
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM reservations WHERE statut='CONFIRMEE'");
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Reservation map(ResultSet rs) throws SQLException {
        Reservation r = new Reservation();
        r.setId(rs.getInt("id"));
        r.setSalleId(rs.getInt("salle_id"));
        r.setUtilisateurId(rs.getInt("utilisateur_id"));
        r.setDateReservation(rs.getString("date_reservation"));
        r.setHeureDebut(rs.getString("heure_debut"));
        r.setHeureFin(rs.getString("heure_fin"));
        r.setMotif(rs.getString("motif"));
        r.setStatut(rs.getString("statut"));
        try { r.setSalleNumero(rs.getString("salle_numero")); } catch (Exception ignored) {}
        try { r.setUtilisateurNom(rs.getString("utilisateur_nom")); } catch (Exception ignored) {}
        return r;
    }
}
