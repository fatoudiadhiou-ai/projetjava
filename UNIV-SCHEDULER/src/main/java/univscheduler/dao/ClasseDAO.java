package univscheduler.dao;

import univscheduler.model.Classe;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClasseDAO {
    private Connection conn;

    public ClasseDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Classe> findAll() {
        List<Classe> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM classes ORDER BY nom");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean save(Classe c) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO classes(nom,filiere,niveau) VALUES(?,?,?)");
            ps.setString(1, c.getNom()); ps.setString(2, c.getFiliere()); ps.setInt(3, c.getNiveau());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Classe c) {
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE classes SET nom=?,filiere=?,niveau=? WHERE id=?");
            ps.setString(1, c.getNom()); ps.setString(2, c.getFiliere());
            ps.setInt(3, c.getNiveau()); ps.setInt(4, c.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM classes WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Classe map(ResultSet rs) throws SQLException {
        return new Classe(rs.getInt("id"), rs.getString("nom"),
            rs.getString("filiere"), rs.getInt("niveau"));
    }
}
