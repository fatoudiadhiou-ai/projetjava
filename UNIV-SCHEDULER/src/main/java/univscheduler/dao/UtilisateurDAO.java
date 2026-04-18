package univscheduler.dao;

import univscheduler.model.Utilisateur;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {
    private Connection conn;

    public UtilisateurDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public Utilisateur authentifier(String email, String motDePasse) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM utilisateurs WHERE email=? AND mot_de_passe=?");
            ps.setString(1, email);
            ps.setString(2, motDePasse);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapResultSet(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM utilisateurs ORDER BY nom");
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Utilisateur> findByRole(String role) {
        List<Utilisateur> list = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateurs WHERE role=? ORDER BY nom");
            ps.setString(1, role);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapResultSet(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean save(Utilisateur u) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES(?,?,?,?,?)");
            ps.setString(1, u.getNom()); ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail()); ps.setString(4, u.getMotDePasse());
            ps.setString(5, u.getRole());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Utilisateur u) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE utilisateurs SET nom=?,prenom=?,email=?,role=? WHERE id=?");
            ps.setString(1, u.getNom()); ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail()); ps.setString(4, u.getRole());
            ps.setInt(5, u.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM utilisateurs WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Utilisateur mapResultSet(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(rs.getString("role"));
        return u;
    }
}
