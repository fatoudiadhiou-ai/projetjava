-- ============================================================
-- UNIV-SCHEDULER : Script SQL de création de la base de données
-- Compatible SQLite
-- ============================================================

PRAGMA foreign_keys = ON;

-- Suppression des tables existantes (ordre inverse des dépendances)
DROP TABLE IF EXISTS reservations;
DROP TABLE IF EXISTS cours;
DROP TABLE IF EXISTS equipements;
DROP TABLE IF EXISTS salles;
DROP TABLE IF EXISTS classes;
DROP TABLE IF EXISTS batiments;
DROP TABLE IF EXISTS utilisateurs;

-- ============================================================
-- TABLE : utilisateurs
-- ============================================================
CREATE TABLE utilisateurs (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nom         TEXT NOT NULL,
    prenom      TEXT NOT NULL,
    email       TEXT UNIQUE NOT NULL,
    mot_de_passe TEXT NOT NULL,
    role        TEXT NOT NULL CHECK(role IN ('ADMIN','GESTIONNAIRE','ENSEIGNANT','ETUDIANT'))
);

-- ============================================================
-- TABLE : batiments
-- ============================================================
CREATE TABLE batiments (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    nom         TEXT NOT NULL,
    localisation TEXT,
    nb_etages   INTEGER DEFAULT 1
);

-- ============================================================
-- TABLE : salles
-- ============================================================
CREATE TABLE salles (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    numero      TEXT NOT NULL,
    capacite    INTEGER NOT NULL,
    type        TEXT NOT NULL CHECK(type IN ('TD','TP','AMPHI','REUNION')),
    batiment_id INTEGER,
    etage       INTEGER DEFAULT 0,
    FOREIGN KEY(batiment_id) REFERENCES batiments(id) ON DELETE SET NULL
);

-- ============================================================
-- TABLE : equipements
-- ============================================================
CREATE TABLE equipements (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    nom      TEXT NOT NULL,
    salle_id INTEGER,
    FOREIGN KEY(salle_id) REFERENCES salles(id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE : classes
-- ============================================================
CREATE TABLE classes (
    id      INTEGER PRIMARY KEY AUTOINCREMENT,
    nom     TEXT NOT NULL,
    filiere TEXT,
    niveau  INTEGER
);

-- ============================================================
-- TABLE : cours
-- ============================================================
CREATE TABLE cours (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    matiere      TEXT NOT NULL,
    enseignant_id INTEGER,
    classe_id    INTEGER,
    salle_id     INTEGER,
    jour         TEXT NOT NULL CHECK(jour IN ('LUNDI','MARDI','MERCREDI','JEUDI','VENDREDI','SAMEDI')),
    heure_debut  TEXT NOT NULL,
    duree        INTEGER NOT NULL,
    type_cours   TEXT DEFAULT 'CM',
    FOREIGN KEY(enseignant_id) REFERENCES utilisateurs(id) ON DELETE SET NULL,
    FOREIGN KEY(classe_id)     REFERENCES classes(id)      ON DELETE SET NULL,
    FOREIGN KEY(salle_id)      REFERENCES salles(id)       ON DELETE SET NULL
);

-- ============================================================
-- TABLE : reservations
-- ============================================================
CREATE TABLE reservations (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    salle_id         INTEGER,
    utilisateur_id   INTEGER,
    date_reservation TEXT NOT NULL,
    heure_debut      TEXT NOT NULL,
    heure_fin        TEXT NOT NULL,
    motif            TEXT,
    statut           TEXT DEFAULT 'CONFIRMEE' CHECK(statut IN ('CONFIRMEE','ANNULEE','EN_ATTENTE')),
    FOREIGN KEY(salle_id)       REFERENCES salles(id)      ON DELETE SET NULL,
    FOREIGN KEY(utilisateur_id) REFERENCES utilisateurs(id) ON DELETE SET NULL
);

-- ============================================================
-- DONNÉES DE DÉMONSTRATION
-- ============================================================

-- Utilisateurs
INSERT INTO utilisateurs(nom,prenom,email,mot_de_passe,role) VALUES
    ('Admin','Système','admin@univ.sn','admin123','ADMIN'),
    ('Diallo','Mamadou','mdiallo@univ.sn','pass123','GESTIONNAIRE'),
    ('Ndiaye','Fatou','fndiaye@univ.sn','pass123','ENSEIGNANT'),
    ('Ba','Ibrahima','iba@univ.sn','pass123','ENSEIGNANT'),
    ('Sow','Aissatou','asow@univ.sn','pass123','ETUDIANT');

-- Bâtiments
INSERT INTO batiments(nom,localisation,nb_etages) VALUES
    ('Bâtiment A','Campus Principal',3),
    ('Bâtiment B','Campus Nord',2),
    ('Amphi Central','Centre Campus',1);

-- Salles
INSERT INTO salles(numero,capacite,type,batiment_id,etage) VALUES
    ('A101',30,'TD',1,1),
    ('A102',25,'TP',1,1),
    ('A201',35,'TD',1,2),
    ('B101',20,'TD',2,1),
    ('B102',30,'TP',2,1),
    ('C001',200,'AMPHI',3,0),
    ('C002',150,'AMPHI',3,0);

-- Équipements
INSERT INTO equipements(nom,salle_id) VALUES
    ('Vidéoprojecteur',1),('Tableau Interactif',1),('Climatisation',1),
    ('Vidéoprojecteur',2),('Ordinateurs (25)',2),
    ('Vidéoprojecteur',6),('Micro HF',6),('Climatisation',6);

-- Classes
INSERT INTO classes(nom,filiere,niveau) VALUES
    ('LI2-A','Informatique',2),
    ('LI2-B','Informatique',2),
    ('LI3-A','Informatique',3);

-- Cours
INSERT INTO cours(matiere,enseignant_id,classe_id,salle_id,jour,heure_debut,duree,type_cours) VALUES
    ('Programmation Java',3,1,1,'LUNDI','08:00',2,'CM'),
    ('Algorithmique',4,1,1,'LUNDI','10:00',2,'TD'),
    ('Bases de Données',3,2,2,'MARDI','08:00',3,'TP'),
    ('Réseaux',4,3,3,'MERCREDI','14:00',2,'CM'),
    ('Mathématiques',3,1,6,'JEUDI','08:00',2,'CM'),
    ('Systèmes d''exploitation',4,2,1,'VENDREDI','10:00',2,'TD');

-- Réservations exemples
INSERT INTO reservations(salle_id,utilisateur_id,date_reservation,heure_debut,heure_fin,motif,statut) VALUES
    (6,2,'2026-04-20','09:00','12:00','Soutenance de projet LI3','CONFIRMEE'),
    (3,3,'2026-04-22','14:00','16:00','Réunion pédagogique','CONFIRMEE');

-- ============================================================
-- FIN DU SCRIPT
-- ============================================================
