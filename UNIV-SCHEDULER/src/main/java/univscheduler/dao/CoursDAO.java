package univscheduler.dao;

import univscheduler.model.Cours;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CoursDAO {
    private Connection conn;

    public CoursDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    private static final String BASE_SQL = """
        SELECT c.*, 
               u.prenom||' '||u.nom as enseignant_nom,
               cl.nom as classe_nom,
               s.numero as salle_numero
        FROM cours c
        LEFT JOIN utilisateurs u ON c.enseignant_id = u.id
        LEFT JOIN classes cl ON c.classe_id = cl.id
        LEFT JOIN salles s ON c.salle_id = s.id
        """;

    public List<Cours> findAll() {
        List<Cours> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery(
                BASE_SQL + " ORDER BY CASE jour WHEN 'LUNDI' THEN 1 WHEN 'MARDI' THEN 2 WHEN 'MERCREDI' THEN 3 WHEN 'JEUDI' THEN 4 WHEN 'VENDREDI' THEN 5 WHEN 'SAMEDI' THEN 6 END, c.heure_debut");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Cours> findByEnseignant(int enseignantId) {
        List<Cours> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(BASE_SQL + " WHERE c.enseignant_id=? ORDER BY c.jour, c.heure_debut");
            ps.setInt(1, enseignantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Cours> findByClasse(int classeId) {
        List<Cours> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(BASE_SQL + " WHERE c.classe_id=? ORDER BY c.jour, c.heure_debut");
            ps.setInt(1, classeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Cours> findByJour(String jour) {
        List<Cours> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement(BASE_SQL + " WHERE c.jour=? ORDER BY c.heure_debut");
            ps.setString(1, jour);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<String> detecterConflits(Cours cours) {
        List<String> conflits = new ArrayList<>();
        try {
            // Conflit salle
            String sqlSalle = """
                SELECT c.*, u.prenom||' '||u.nom as enseignant_nom, cl.nom as classe_nom
                FROM cours c
                LEFT JOIN utilisateurs u ON c.enseignant_id=u.id
                LEFT JOIN classes cl ON c.classe_id=cl.id
                WHERE c.salle_id=? AND c.jour=? AND c.id!=?
                AND NOT (
                    time(c.heure_debut,'+'||c.duree||' hours') <= ? OR
                    time(?,?||' hours') <= c.heure_debut
                )""";
            PreparedStatement ps = conn.prepareStatement(sqlSalle);
            ps.setInt(1, cours.getSalleId());
            ps.setString(2, cours.getJour());
            ps.setInt(3, cours.getId());
            ps.setString(4, cours.getHeureDebut());
            ps.setString(5, cours.getHeureDebut());
            ps.setString(6, "+"+cours.getDuree());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                conflits.add("⚠ SALLE OCCUPÉE: " + rs.getString("classe_nom") + " - "
                    + rs.getString("matiere") + " (" + rs.getString("heure_debut") + ")");
            }

            // Conflit enseignant
            if (cours.getEnseignantId() > 0) {
                String sqlEns = """
                    SELECT c.*, cl.nom as classe_nom
                    FROM cours c LEFT JOIN classes cl ON c.classe_id=cl.id
                    WHERE c.enseignant_id=? AND c.jour=? AND c.id!=?
                    AND NOT (
                        time(c.heure_debut,'+'||c.duree||' hours') <= ? OR
                        time(?,?||' hours') <= c.heure_debut
                    )""";
                PreparedStatement ps2 = conn.prepareStatement(sqlEns);
                ps2.setInt(1, cours.getEnseignantId());
                ps2.setString(2, cours.getJour());
                ps2.setInt(3, cours.getId());
                ps2.setString(4, cours.getHeureDebut());
                ps2.setString(5, cours.getHeureDebut());
                ps2.setString(6, "+"+cours.getDuree());
                ResultSet rs2 = ps2.executeQuery();
                while (rs2.next()) {
                    conflits.add("⚠ ENSEIGNANT INDISPONIBLE: déjà assigné à "
                        + rs2.getString("classe_nom") + " - " + rs2.getString("matiere")
                        + " (" + rs2.getString("heure_debut") + ")");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return conflits;
    }

    public boolean save(Cours c) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES(?,?,?,?,?,?,?,?)");
            ps.setString(1, c.getMatiere()); ps.setInt(2, c.getEnseignantId());
            ps.setInt(3, c.getClasseId()); ps.setInt(4, c.getSalleId());
            ps.setString(5, c.getJour()); ps.setString(6, c.getHeureDebut());
            ps.setInt(7, c.getDuree()); ps.setString(8, c.getTypeCours());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Cours c) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE cours SET matiere=?,enseignant_id=?,classe_id=?,salle_id=?,jour=?,heure_debut=?,duree=?,type_cours=? WHERE id=?");
            ps.setString(1, c.getMatiere()); ps.setInt(2, c.getEnseignantId());
            ps.setInt(3, c.getClasseId()); ps.setInt(4, c.getSalleId());
            ps.setString(5, c.getJour()); ps.setString(6, c.getHeureDebut());
            ps.setInt(7, c.getDuree()); ps.setString(8, c.getTypeCours());
            ps.setInt(9, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM cours WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int countAll() {
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM cours");
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int countConflits() {
        // Simplified conflict count
        try {
            String sql = """
                SELECT COUNT(*) FROM (
                    SELECT c1.id FROM cours c1
                    JOIN cours c2 ON c1.salle_id=c2.salle_id AND c1.jour=c2.jour AND c1.id<c2.id
                    WHERE NOT (
                        time(c1.heure_debut,'+'||c1.duree||' hours') <= c2.heure_debut OR
                        time(c2.heure_debut,'+'||c2.duree||' hours') <= c1.heure_debut
                    )
                )""";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Cours map(ResultSet rs) throws SQLException {
        Cours c = new Cours();
        c.setId(rs.getInt("id"));
        c.setMatiere(rs.getString("matiere"));
        c.setJour(rs.getString("jour"));
        c.setHeureDebut(rs.getString("heure_debut"));
        c.setDuree(rs.getInt("duree"));
        c.setTypeCours(rs.getString("type_cours"));
        c.setEnseignantId(rs.getInt("enseignant_id"));
        c.setClasseId(rs.getInt("classe_id"));
        c.setSalleId(rs.getInt("salle_id"));
        try { c.setEnseignantNom(rs.getString("enseignant_nom")); } catch (Exception ignored) {}
        try { c.setClasseNom(rs.getString("classe_nom")); } catch (Exception ignored) {}
        try { c.setSalleNumero(rs.getString("salle_numero")); } catch (Exception ignored) {}
        return c;
    }
}
