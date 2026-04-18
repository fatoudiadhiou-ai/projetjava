package univscheduler.dao;

import univscheduler.model.Batiment;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BatimentDAO {
    private Connection conn;

    public BatimentDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Batiment> findAll() {
        List<Batiment> list = new ArrayList<>();
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM batiments ORDER BY nom");
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean save(Batiment b) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO batiments(nom,localisation,nb_etages) VALUES(?,?,?)");
            ps.setString(1, b.getNom()); ps.setString(2, b.getLocalisation());
            ps.setInt(3, b.getNbEtages());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Batiment b) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE batiments SET nom=?,localisation=?,nb_etages=? WHERE id=?");
            ps.setString(1, b.getNom()); ps.setString(2, b.getLocalisation());
            ps.setInt(3, b.getNbEtages()); ps.setInt(4, b.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM batiments WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Batiment map(ResultSet rs) throws SQLException {
        return new Batiment(rs.getInt("id"), rs.getString("nom"),
            rs.getString("localisation"), rs.getInt("nb_etages"));
    }
}
