package univscheduler.ui.panels;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.UIConstants;
import univscheduler.ui.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel implements MainFrame.Refreshable {

    private CoursDAO coursDAO = new CoursDAO();
    private SalleDAO salleDAO = new SalleDAO();
    private ReservationDAO reservDAO = new ReservationDAO();
    private UtilisateurDAO userDAO = new UtilisateurDAO();
    private JPanel statsRow, recentPanel, calPreviewPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        // En-tête
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Tableau de bord");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Vue d'ensemble de l'application UNIV-SCHEDULER");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(UIConstants.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // Corps scrollable
        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(UIConstants.BG_MAIN);

        // Ligne stats
        statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        body.add(statsRow);
        body.add(Box.createVerticalStrut(20));

        // Ligne inférieure
        JPanel bottomRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomRow.setOpaque(false);

        recentPanel = buildRecentCoursPanel();
        calPreviewPanel = buildConflitsPanel();

        bottomRow.add(recentPanel);
        bottomRow.add(calPreviewPanel);
        body.add(bottomRow);

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setBackground(UIConstants.BG_MAIN);
        scroll.getViewport().setBackground(UIConstants.BG_MAIN);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    @Override
    public void refresh() {
        refreshStats();
        refreshRecentCours();
        refreshConflits();
        revalidate(); repaint();
    }

    private void refreshStats() {
        statsRow.removeAll();
        int nbCours = coursDAO.countAll();
        int nbSalles = salleDAO.countAll();
        int nbReservations = reservDAO.countAll();
        int nbConflits = coursDAO.countConflits();
        List<Utilisateur> users = userDAO.findAll();

        statsRow.add(buildStatCard("📅", String.valueOf(nbCours), "Cours planifiés", UIConstants.PRIMARY, new Color(230, 240, 255)));
        statsRow.add(buildStatCard("🏫", String.valueOf(nbSalles), "Salles disponibles", UIConstants.ACCENT, new Color(225, 248, 242)));
        statsRow.add(buildStatCard("📝", String.valueOf(nbReservations), "Réservations actives", new Color(255, 140, 0), new Color(255, 245, 225)));
        statsRow.add(buildStatCard("⚠", String.valueOf(nbConflits), "Conflits détectés",
            nbConflits > 0 ? UIConstants.DANGER : UIConstants.SUCCESS,
            nbConflits > 0 ? new Color(255, 235, 235) : new Color(230, 250, 235)));
    }

    private JPanel buildStatCard(String icon, String value, String label, Color accentColor, Color bgColor) {
        RoundedPanel card = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, true);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        // Cercle coloré derrière l'icône
        JPanel iconCircle = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconCircle.setOpaque(false);
        iconCircle.setPreferredSize(new Dimension(50, 50));
        iconCircle.add(iconLbl);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(accentColor);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(UIConstants.FONT_SMALL);
        labelLbl.setForeground(UIConstants.TEXT_SECONDARY);

        top.add(iconCircle, BorderLayout.EAST);
        top.add(valueLbl, BorderLayout.WEST);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        bottom.setOpaque(false);
        bottom.add(labelLbl);

        card.add(top, BorderLayout.CENTER);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildRecentCoursPanel() {
        RoundedPanel panel = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, true);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setName("recent");
        return panel;
    }

    private JPanel buildConflitsPanel() {
        RoundedPanel panel = new RoundedPanel(UIConstants.CARD_RADIUS, UIConstants.BG_CARD, true);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setName("conflits");
        return panel;
    }

    private void refreshRecentCours() {
        recentPanel.removeAll();

        JLabel title = new JLabel("📅  Cours du Lundi");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        recentPanel.add(title, BorderLayout.NORTH);

        List<Cours> cours = coursDAO.findByJour("LUNDI");

        if (cours.isEmpty()) {
            JLabel empty = new JLabel("Aucun cours ce jour");
            empty.setFont(UIConstants.FONT_BODY);
            empty.setForeground(UIConstants.TEXT_SECONDARY);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            recentPanel.add(empty, BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel();
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            list.setOpaque(false);

            for (Cours c : cours) {
                JPanel row = buildCoursRow(c);
                list.add(row);
                list.add(Box.createVerticalStrut(8));
            }

            JScrollPane scroll = new JScrollPane(list);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            recentPanel.add(scroll, BorderLayout.CENTER);
        }
    }

    private JPanel buildCoursRow(Cours c) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // Bande colorée
        JPanel colorBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIConstants.getCoursColor(c.getTypeCours()));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 4, 4);
                g2.dispose();
            }
        };
        colorBar.setPreferredSize(new Dimension(5, 0));
        colorBar.setOpaque(false);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel matiere = new JLabel(c.getMatiere());
        matiere.setFont(UIConstants.FONT_BOLD);
        matiere.setForeground(UIConstants.TEXT_PRIMARY);
        JLabel detail = new JLabel(c.getClasseNom() + " · " + c.getSalleNumero() + " · " + c.getEnseignantNom());
        detail.setFont(UIConstants.FONT_SMALL);
        detail.setForeground(UIConstants.TEXT_SECONDARY);
        info.add(matiere); info.add(detail);

        JLabel heure = new JLabel(c.getHeureDebut() + " - " + c.getHeureFin());
        heure.setFont(new Font("Segoe UI", Font.BOLD, 12));
        heure.setForeground(UIConstants.PRIMARY);
        heure.setBorder(new EmptyBorder(0, 8, 0, 0));

        row.add(colorBar, BorderLayout.WEST);
        row.add(info, BorderLayout.CENTER);
        row.add(heure, BorderLayout.EAST);

        // Fond hover
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        return row;
    }

    private void refreshConflits() {
        calPreviewPanel.removeAll();

        JLabel title = new JLabel("⚠  Détection des conflits");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 12, 0));
        calPreviewPanel.add(title, BorderLayout.NORTH);

        // Vérifier tous les cours pour conflits
        List<Cours> allCours = coursDAO.findAll();
        JPanel conflitList = new JPanel();
        conflitList.setLayout(new BoxLayout(conflitList, BoxLayout.Y_AXIS));
        conflitList.setOpaque(false);

        int conflitCount = 0;
        for (Cours c : allCours) {
            List<String> conflits = coursDAO.detecterConflits(c);
            for (String conflit : conflits) {
                JPanel row = buildConflitRow(c.getMatiere() + " (" + c.getJour() + " " + c.getHeureDebut() + ")", conflit);
                conflitList.add(row);
                conflitList.add(Box.createVerticalStrut(6));
                conflitCount++;
                if (conflitCount >= 5) break;
            }
            if (conflitCount >= 5) break;
        }

        if (conflitCount == 0) {
            JPanel okPanel = new JPanel(new GridBagLayout());
            okPanel.setOpaque(false);
            JLabel okLbl = new JLabel("<html><div style='text-align:center'>✅<br><b>Aucun conflit détecté</b><br><small>Tous les emplois du temps sont cohérents</small></div></html>");
            okLbl.setFont(UIConstants.FONT_BODY);
            okLbl.setForeground(UIConstants.SUCCESS);
            okLbl.setHorizontalAlignment(SwingConstants.CENTER);
            okPanel.add(okLbl);
            calPreviewPanel.add(okPanel, BorderLayout.CENTER);
        } else {
            JScrollPane scroll = new JScrollPane(conflitList);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            calPreviewPanel.add(scroll, BorderLayout.CENTER);
        }
    }

    private JPanel buildConflitRow(String cours, String conflit) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBackground(new Color(255, 240, 240));
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 200, 200), 1, true),
            new EmptyBorder(8, 10, 8, 10)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        JLabel coursLbl = new JLabel(cours);
        coursLbl.setFont(UIConstants.FONT_BOLD);
        coursLbl.setForeground(UIConstants.DANGER);
        JLabel conflitLbl = new JLabel(conflit);
        conflitLbl.setFont(UIConstants.FONT_SMALL);
        conflitLbl.setForeground(new Color(160, 40, 40));
        info.add(coursLbl); info.add(conflitLbl);
        row.add(info, BorderLayout.CENTER);
        return row;
    }
}
