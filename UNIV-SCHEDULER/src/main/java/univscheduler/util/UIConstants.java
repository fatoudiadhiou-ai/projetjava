package univscheduler.util;

import java.awt.*;

public class UIConstants {
    // Couleurs principales
    public static final Color PRIMARY       = new Color(25, 82, 157);
    public static final Color PRIMARY_DARK  = new Color(15, 55, 115);
    public static final Color PRIMARY_LIGHT = new Color(52, 118, 202);
    public static final Color ACCENT        = new Color(0, 168, 132);
    public static final Color DANGER        = new Color(220, 53, 69);
    public static final Color WARNING       = new Color(255, 170, 0);
    public static final Color SUCCESS       = new Color(40, 167, 69);

    // Fonds
    public static final Color BG_MAIN      = new Color(245, 247, 252);
    public static final Color BG_SIDEBAR   = new Color(18, 55, 110);
    public static final Color BG_CARD      = Color.WHITE;
    public static final Color BG_TABLE_ALT = new Color(240, 245, 255);

    // Textes
    public static final Color TEXT_PRIMARY   = new Color(30, 40, 60);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 145);
    public static final Color TEXT_WHITE     = Color.WHITE;
    public static final Color TEXT_SIDEBAR   = new Color(180, 200, 230);

    // Bordures
    public static final Color BORDER = new Color(218, 226, 240);

    // Polices
    public static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY     = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL    = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SIDEBAR  = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SIDEBAR_TITLE = new Font("Segoe UI", Font.BOLD, 12);

    // Constantes de dimension
    public static final int SIDEBAR_WIDTH  = 230;
    public static final int HEADER_HEIGHT  = 60;
    public static final int CARD_RADIUS    = 12;
    public static final int PADDING        = 16;
    public static final int CORNER_RADIUS  = 8;

    // Jours de la semaine
    public static final String[] JOURS = {"LUNDI","MARDI","MERCREDI","JEUDI","VENDREDI","SAMEDI"};
    public static final String[] JOURS_FR = {"Lundi","Mardi","Mercredi","Jeudi","Vendredi","Samedi"};
    public static final String[] HEURES = {"07:00","08:00","09:00","10:00","11:00","12:00","13:00","14:00","15:00","16:00","17:00","18:00","19:00"};
    public static final String[] TYPES_SALLE = {"TD","TP","AMPHI","REUNION"};
    public static final String[] ROLES = {"ADMIN","GESTIONNAIRE","ENSEIGNANT","ETUDIANT"};

    // Couleurs par type de cours/salle
    public static Color getCoursColor(String type) {
        if (type == null) return PRIMARY_LIGHT;
        return switch (type) {
            case "CM"  -> new Color(52, 118, 202);
            case "TD"  -> new Color(0, 168, 132);
            case "TP"  -> new Color(255, 140, 0);
            case "Examen" -> new Color(220, 53, 69);
            default    -> PRIMARY_LIGHT;
        };
    }

    public static Color getSalleTypeColor(String type) {
        if (type == null) return PRIMARY;
        return switch (type) {
            case "TD"     -> new Color(0, 150, 120);
            case "TP"     -> new Color(200, 100, 0);
            case "AMPHI"  -> new Color(80, 30, 160);
            case "REUNION"-> new Color(0, 100, 180);
            default       -> PRIMARY;
        };
    }
}
