package univscheduler.util;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:univ_scheduler.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            initializeDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    public Connection getConnection() { return connection; }

    private void initializeDatabase() throws SQLException {
        Statement stmt = connection.createStatement();

        // Utilisateurs
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prenom TEXT NOT NULL,
                email TEXT UNIQUE NOT NULL,
                mot_de_passe TEXT NOT NULL,
                role TEXT NOT NULL CHECK(role IN ('ADMIN','GESTIONNAIRE','ENSEIGNANT','ETUDIANT'))
            )""");

        // Bâtiments
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS batiments (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                localisation TEXT,
                nb_etages INTEGER DEFAULT 1
            )""");

        // Salles
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS salles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero TEXT NOT NULL,
                capacite INTEGER NOT NULL,
                type TEXT NOT NULL CHECK(type IN ('TD','TP','AMPHI','REUNION')),
                batiment_id INTEGER,
                etage INTEGER DEFAULT 0,
                FOREIGN KEY(batiment_id) REFERENCES batiments(id)
            )""");

        // Équipements
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS equipements (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                salle_id INTEGER,
                FOREIGN KEY(salle_id) REFERENCES salles(id) ON DELETE CASCADE
            )""");

        // Classes / Groupes
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS classes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                filiere TEXT,
                niveau INTEGER
            )""");

        // Cours
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS cours (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                matiere TEXT NOT NULL,
                enseignant_id INTEGER,
                classe_id INTEGER,
                salle_id INTEGER,
                jour TEXT NOT NULL CHECK(jour IN ('LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI')),
                heure_debut TEXT NOT NULL,
                duree INTEGER NOT NULL,
                type_cours TEXT DEFAULT 'CM',
                FOREIGN KEY(enseignant_id) REFERENCES utilisateurs(id),
                FOREIGN KEY(classe_id) REFERENCES classes(id),
                FOREIGN KEY(salle_id) REFERENCES salles(id)
            )""");

        // Réservations ponctuelles
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS reservations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                salle_id INTEGER,
                utilisateur_id INTEGER,
                date_reservation TEXT NOT NULL,
                heure_debut TEXT NOT NULL,
                heure_fin TEXT NOT NULL,
                motif TEXT,
                statut TEXT DEFAULT 'CONFIRMEE',
                FOREIGN KEY(salle_id) REFERENCES salles(id),
                FOREIGN KEY(utilisateur_id) REFERENCES utilisateurs(id)
            )""");

        insertDonneesDemo();
        stmt.close();
    }

    private void insertDonneesDemo() throws SQLException {
        // Vérifier si déjà initialisé
        ResultSet rs = connection.createStatement().executeQuery("SELECT COUNT(*) FROM utilisateurs");
        if (rs.next() && rs.getInt(1) > 0) { rs.close(); return; }
        rs.close();

        Statement s = connection.createStatement();
        // Utilisateurs
        s.execute("INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES('Admin','Système','admin@univ.sn','admin123','ADMIN')");
        s.execute("INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES('Diallo','Mamadou','mdiallo@univ.sn','pass123','GESTIONNAIRE')");
        s.execute("INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES('Ndiaye','Fatou','fndiaye@univ.sn','pass123','ENSEIGNANT')");
        s.execute("INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES('Ba','Ibrahima','iba@univ.sn','pass123','ENSEIGNANT')");
        s.execute("INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES('Sow','Aissatou','asow@univ.sn','pass123','ETUDIANT')");

        // Bâtiments
        s.execute("INSERT INTO batiments(nom,localisation,nb_etages) VALUES('Bâtiment A','Campus Principal',3)");
        s.execute("INSERT INTO batiments(nom,localisation,nb_etages) VALUES('Bâtiment B','Campus Nord',2)");
        s.execute("INSERT INTO batiments(nom,localisation,nb_etages) VALUES('Amphi Central','Centre Campus',1)");

        // Salles
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('A101',30,'TD',1,1)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('A102',25,'TP',1,1)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('A201',35,'TD',1,2)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('B101',20,'TD',2,1)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('B102',30,'TP',2,1)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('C001',200,'AMPHI',3,0)");
        s.execute("INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES('C002',150,'AMPHI',3,0)");

        // Équipements
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Vidéoprojecteur',1)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Tableau Interactif',1)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Climatisation',1)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Vidéoprojecteur',2)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Ordinateurs (25)',2)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Vidéoprojecteur',6)");
        s.execute("INSERT INTO equipements(nom,salle_id) VALUES('Micro HF',6)");

        // Classes
        s.execute("INSERT INTO classes(nom,filiere,niveau) VALUES('LI2-A','Informatique',2)");
        s.execute("INSERT INTO classes(nom,filiere,niveau) VALUES('LI2-B','Informatique',2)");
        s.execute("INSERT INTO classes(nom,filiere,niveau) VALUES('LI3-A','Informatique',3)");

        // Cours
        s.execute("INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES('Programmation Java',3,1,1,'LUNDI','08:00',2,'CM')");
        s.execute("INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES('Algorithmique',4,1,1,'LUNDI','10:00',2,'TD')");
        s.execute("INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES('Bases de Données',3,2,2,'MARDI','08:00',3,'TP')");
        s.execute("INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES('Réseaux',4,3,3,'MERCREDI','14:00',2,'CM')");
        s.execute("INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES('Mathématiques',3,1,6,'JEUDI','08:00',2,'CM')");

        s.close();
    }
}
