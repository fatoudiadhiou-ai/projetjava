package univscheduler.dao;

import univscheduler.model.Salle;
import univscheduler.util.DatabaseManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalleDAO {
    private Connection conn;

    public SalleDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    public List<Salle> findAll() {
        List<Salle> list = new ArrayList<>();
        try {
            String sql = """
                SELECT s.*, b.nom as batiment_nom 
                FROM salles s LEFT JOIN batiments b ON s.batiment_id = b.id
                ORDER BY s.numero""";
            ResultSet rs = conn.createStatement().executeQuery(sql);
            while (rs.next()) {
                Salle s = map(rs);
                s.setEquipements(getEquipements(s.getId()));
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public List<Salle> findDisponibles(String jour, String heureDebut, int duree) {
        List<Salle> list = new ArrayList<>();
        try {
            String sql = """
                SELECT s.*, b.nom as batiment_nom FROM salles s 
                LEFT JOIN batiments b ON s.batiment_id = b.id
                WHERE s.id NOT IN (
                    SELECT DISTINCT salle_id FROM cours 
                    WHERE jour=? AND (
                        (heure_debut <= ? AND time(heure_debut, '+'||duree||' hours') > ?) OR
                        (heure_debut < time(?, '+'||? ||' hours') AND heure_debut >= ?)
                    )
                ) ORDER BY s.type, s.capacite""";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, jour); ps.setString(2, heureDebut);
            ps.setString(3, heureDebut); ps.setString(4, heureDebut);
            ps.setString(5, String.valueOf(duree)); ps.setString(6, heureDebut);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Salle s = map(rs);
                s.setEquipements(getEquipements(s.getId()));
                list.add(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return findAll();
        }
        return list;
    }

    public List<Salle> findByCriteres(String type, int capaciteMin, String equipement) {
        List<Salle> list = new ArrayList<>();
        try {
            StringBuilder sql = new StringBuilder(
                "SELECT s.*, b.nom as batiment_nom FROM salles s LEFT JOIN batiments b ON s.batiment_id=b.id WHERE 1=1");
            List<Object> params = new ArrayList<>();
            if (type != null && !type.isEmpty() && !type.equals("Tous")) {
                sql.append(" AND s.type=?"); params.add(type);
            }
            if (capaciteMin > 0) {
                sql.append(" AND s.capacite>=?"); params.add(capaciteMin);
            }
            if (equipement != null && !equipement.isEmpty()) {
                sql.append(" AND s.id IN (SELECT salle_id FROM equipements WHERE nom LIKE ?)");
                params.add("%" + equipement + "%");
            }
            sql.append(" ORDER BY s.type, s.capacite");
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                if (params.get(i) instanceof Integer) ps.setInt(i+1, (Integer)params.get(i));
                else ps.setString(i+1, (String)params.get(i));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Salle s = map(rs);
                s.setEquipements(getEquipements(s.getId()));
                list.add(s);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean save(Salle s) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES(?,?,?,?,?)");
            ps.setString(1, s.getNumero()); ps.setInt(2, s.getCapacite());
            ps.setString(3, s.getType()); ps.setInt(4, s.getBatimentId());
            ps.setInt(5, s.getEtage());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Salle s) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE salles SET numero=?,capacite=?,type=?,batiment_id=?,etage=? WHERE id=?");
            ps.setString(1, s.getNumero()); ps.setInt(2, s.getCapacite());
            ps.setString(3, s.getType()); ps.setInt(4, s.getBatimentId());
            ps.setInt(5, s.getEtage()); ps.setInt(6, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM salles WHERE id=?");
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public void ajouterEquipement(int salleId, String nomEquipement) {
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO equipements(nom,salle_id) VALUES(?,?)");
            ps.setString(1, nomEquipement); ps.setInt(2, salleId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void supprimerEquipements(int salleId) {
        try {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM equipements WHERE salle_id=?");
            ps.setInt(1, salleId);
            ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private List<String> getEquipements(int salleId) {
        List<String> equips = new ArrayList<>();
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT nom FROM equipements WHERE salle_id=?");
            ps.setInt(1, salleId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) equips.add(rs.getString("nom"));
        } catch (SQLException e) { e.printStackTrace(); }
        return equips;
    }

    public int countAll() {
        try {
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM salles");
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private Salle map(ResultSet rs) throws SQLException {
        Salle s = new Salle();
        s.setId(rs.getInt("id"));
        s.setNumero(rs.getString("numero"));
        s.setCapacite(rs.getInt("capacite"));
        s.setType(rs.getString("type"));
        s.setBatimentId(rs.getInt("batiment_id"));
        s.setEtage(rs.getInt("etage"));
        try { s.setBatimentNom(rs.getString("batiment_nom")); } catch (Exception ignored) {}
        return s;
    }
}
