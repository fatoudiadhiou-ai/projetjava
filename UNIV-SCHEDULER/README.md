# 🎓 UNIV-SCHEDULER
## Application de Gestion Intelligente des Salles et des Emplois du Temps

> Projet Java — Licence 2 Informatique | Programmation Orientée Objet Java

---

## 📋 Description

UNIV-SCHEDULER est une application de bureau Java permettant de gérer les salles et les emplois du temps d'une université. Elle offre une interface graphique moderne (Swing) avec gestion des conflits horaires, réservations ponctuelles et tableau de bord statistique.

---

## 🚀 Lancement rapide

### Prérequis
- **Java 17 ou supérieur** ([télécharger](https://adoptium.net))
- Système : Windows, macOS ou Linux

### Démarrer l'application
```bash
java -jar univ-scheduler.jar
```

### Comptes de démonstration

| Rôle          | Email                | Mot de passe |
|---------------|----------------------|--------------|
| Administrateur | admin@univ.sn       | admin123     |
| Gestionnaire   | mdiallo@univ.sn     | pass123      |
| Enseignant     | fndiaye@univ.sn     | pass123      |
| Étudiant       | asow@univ.sn        | pass123      |

---

## 🏗️ Architecture du projet

```
univ-scheduler/
├── src/main/java/univscheduler/
│   ├── Main.java                    ← Point d'entrée
│   ├── model/                       ← Entités métier
│   │   ├── Utilisateur.java
│   │   ├── Batiment.java
│   │   ├── Salle.java
│   │   ├── Cours.java
│   │   ├── Classe.java
│   │   └── Reservation.java
│   ├── dao/                         ← Accès base de données
│   │   ├── UtilisateurDAO.java
│   │   ├── BatimentDAO.java
│   │   ├── SalleDAO.java
│   │   ├── CoursDAO.java
│   │   ├── ClasseDAO.java
│   │   └── ReservationDAO.java
│   ├── service/                     ← Logique métier
│   ├── ui/                          ← Interface graphique
│   │   ├── LoginFrame.java          ← Écran de connexion
│   │   ├── MainFrame.java           ← Fenêtre principale
│   │   ├── ModernButton.java        ← Composants UI custom
│   │   ├── RoundedPanel.java
│   │   ├── panels/                  ← Panneaux principaux
│   │   │   ├── DashboardPanel.java
│   │   │   ├── EmploiDuTempsPanel.java
│   │   │   ├── SallesPanel.java
│   │   │   ├── ReservationsPanel.java
│   │   │   ├── BatimentsPanel.java
│   │   │   ├── ClassesPanel.java
│   │   │   └── UtilisateursPanel.java
│   │   └── dialogs/                 ← Boîtes de dialogue
│   │       ├── CoursDialog.java
│   │       ├── SalleDialog.java
│   │       └── ReservationDialog.java
│   └── util/
│       ├── DatabaseManager.java     ← Singleton SQLite
│       ├── SessionManager.java      ← Session utilisateur
│       └── UIConstants.java         ← Constantes UI
├── lib/
│   └── sqlite-jdbc.jar              ← Driver SQLite
├── database.sql                     ← Script SQL
└── README.md
```

---

## ✨ Fonctionnalités

### 👤 Gestion des utilisateurs (Admin)
- Créer / modifier / supprimer des comptes
- Rôles : Admin, Gestionnaire, Enseignant, Étudiant
- Connexion sécurisée par email/mot de passe

### 🏢 Gestion des infrastructures (Admin / Gestionnaire)
- Gestion des **bâtiments** (nom, localisation, étages)
- Gestion des **salles** (numéro, capacité, type TD/TP/Amphi/Réunion)
- Gestion des **équipements** par salle (vidéoprojecteur, clim...)

### 📅 Emplois du temps (Admin / Gestionnaire)
- Vue calendrier hebdomadaire en grille colorée
- Créer / modifier / supprimer des cours
- Filtrage par classe
- **Détection automatique des conflits** (salle déjà occupée, enseignant indisponible)
- Avertissement lors de la saisie d'un cours conflictuel

### 📝 Réservations ponctuelles (Tous les utilisateurs)
- Réserver une salle pour un événement (soutenance, réunion...)
- Vérification automatique des conflits de réservation
- Gestion du statut (confirmée / annulée)

### 📊 Tableau de bord
- Statistiques : nombre de cours, salles, réservations, conflits
- Aperçu des cours du lundi
- Liste des conflits détectés en temps réel

---

## 🛠️ Compilation depuis les sources

```bash
# 1. Compiler
find src -name "*.java" > sources.txt
mkdir -p out/classes
javac -cp lib/sqlite-jdbc.jar -d out/classes @sources.txt

# 2. Extraire le driver SQLite dans les classes
cd out/classes && jar xf ../../lib/sqlite-jdbc.jar && cd ../..

# 3. Créer le JAR exécutable
echo "Main-Class: univscheduler.Main" > MANIFEST.MF
jar cfm univ-scheduler.jar MANIFEST.MF -C out/classes .

# 4. Lancer
java -jar univ-scheduler.jar
```

---

## 💾 Base de données

La base de données SQLite (`univ_scheduler.db`) est créée **automatiquement** au premier lancement dans le répertoire courant.

Pour repartir d'une base vierge :
```bash
rm univ_scheduler.db
java -jar univ-scheduler.jar
```

Pour créer manuellement avec SQLite CLI :
```bash
sqlite3 univ_scheduler.db < database.sql
```

---

## 🔧 Technologies

| Technologie | Utilisation |
|-------------|-------------|
| Java 21     | Langage principal |
| Swing       | Interface graphique |
| SQLite      | Base de données embarquée |
| JDBC        | Accès base de données |
| JAR exécutable | Livrable final |

---

## 📐 Patterns de conception utilisés

- **Singleton** — `DatabaseManager`, `SessionManager`
- **DAO (Data Access Object)** — Séparation logique métier / accès données
- **MVC** — Modèles (model/), Vue (ui/), Contrôleur (dao/ + service/)
- **Observer** — Rafraîchissement des panels via interface `Refreshable`

---

## 👥 Rôles et permissions

| Fonctionnalité            | Admin | Gestionnaire | Enseignant | Étudiant |
|--------------------------|:-----:|:------------:|:----------:|:--------:|
| Tableau de bord           | ✅    | ✅           | ✅         | ✅       |
| Voir emplois du temps     | ✅    | ✅           | ✅         | ✅       |
| Ajouter/modifier cours    | ✅    | ✅           | ❌         | ❌       |
| Gérer salles              | ✅    | ✅           | ❌         | ❌       |
| Gérer bâtiments           | ✅    | ✅           | ❌         | ❌       |
| Gérer classes             | ✅    | ✅           | ❌         | ❌       |
| Faire une réservation     | ✅    | ✅           | ✅         | ✅       |
| Gérer utilisateurs        | ✅    | ❌           | ❌         | ❌       |

---

*UNIV-SCHEDULER — Projet POO Java, L2 Informatique*
