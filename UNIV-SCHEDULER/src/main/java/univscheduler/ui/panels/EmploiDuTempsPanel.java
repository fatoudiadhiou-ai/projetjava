package univscheduler.ui.panels;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.*;
import univscheduler.ui.dialogs.CoursDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class EmploiDuTempsPanel extends JPanel implements MainFrame.Refreshable {

    private CoursDAO coursDAO = new CoursDAO();
    private ClasseDAO classeDAO = new ClasseDAO();
    private JPanel calendarGrid;
    private JComboBox<Object> filtreCombo;
    private static final int CELL_W = 155, CELL_H = 70;
    private static final String[] HEURES = {"07h","08h","09h","10h","11h","12h","13h","14h","15h","16h","17h","18h","19h"};

    public EmploiDuTempsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("📅  Emplois du temps");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Barre d'outils
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        JLabel filtreLbl = new JLabel("Classe :");
        filtreLbl.setFont(UIConstants.FONT_BODY);

        filtreCombo = new JComboBox<>();
        filtreCombo.setPreferredSize(new Dimension(200, 34));
        filtreCombo.setFont(UIConstants.FONT_BODY);
        filtreCombo.addItem("Tous les cours");

        for (Classe c : classeDAO.findAll()) filtreCombo.addItem(c);
        filtreCombo.addActionListener(e -> refreshCalendar());

        SessionManager sm = SessionManager.getInstance();
        ModernButton addBtn = new ModernButton("+ Ajouter cours", UIConstants.ACCENT);
        addBtn.addActionListener(e -> {
            CoursDialog dlg = new CoursDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
            dlg.setVisible(true);
            if (dlg.isSaved()) refresh();
        });

        toolbar.add(filtreLbl);
        toolbar.add(filtreCombo);
        if (sm.canManage()) toolbar.add(addBtn);

        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Calendrier
        calendarGrid = new JPanel();
        calendarGrid.setBackground(UIConstants.BG_MAIN);

        JScrollPane scroll = new JScrollPane(calendarGrid);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        scroll.getViewport().setBackground(UIConstants.BG_MAIN);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    @Override public void refresh() {
        refreshCalendar();
    }

    private void refreshCalendar() {
        calendarGrid.removeAll();
        calendarGrid.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        int cols = UIConstants.JOURS.length + 1;
        int rows = HEURES.length + 1;

        // En-têtes jours
        gbc.gridy = 0; gbc.ipady = 0;
        gbc.fill = GridBagConstraints.BOTH;

        // Coin vide
        gbc.gridx = 0; gbc.gridy = 0;
        JPanel corner = createHeaderCell("Heure", true);
        corner.setPreferredSize(new Dimension(60, 40));
        calendarGrid.add(corner, gbc);

        for (int j = 0; j < UIConstants.JOURS.length; j++) {
            gbc.gridx = j + 1;
            JPanel dayHeader = createHeaderCell(UIConstants.JOURS_FR[j], true);
            dayHeader.setPreferredSize(new Dimension(CELL_W, 40));
            calendarGrid.add(dayHeader, gbc);
        }

        // Lignes heures
        List<Cours> allCours = getCoursFiltres();
        Map<String, List<Cours>> coursMap = new HashMap<>();
        for (Cours c : allCours) {
            String key = c.getJour() + "_" + c.getHeureDebut().substring(0, 2);
            coursMap.computeIfAbsent(key, k -> new ArrayList<>()).add(c);
        }

        for (int h = 0; h < HEURES.length; h++) {
            gbc.gridy = h + 1;
            // Heure
            gbc.gridx = 0;
            JPanel heureCell = createHeaderCell(HEURES[h], false);
            heureCell.setPreferredSize(new Dimension(60, CELL_H));
            calendarGrid.add(heureCell, gbc);

            // Jours
            for (int j = 0; j < UIConstants.JOURS.length; j++) {
                gbc.gridx = j + 1;
                String jourKey = UIConstants.JOURS[j] + "_" + String.format("%02d", h + 7);
                List<Cours> cellCours = coursMap.getOrDefault(jourKey, new ArrayList<>());

                JPanel cell = createCourseCell(cellCours, j, h);
                cell.setPreferredSize(new Dimension(CELL_W, CELL_H));
                calendarGrid.add(cell, gbc);
            }
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private List<Cours> getCoursFiltres() {
        Object sel = filtreCombo.getSelectedItem();
        if (sel instanceof Classe c) return coursDAO.findByClasse(c.getId());
        SessionManager sm = SessionManager.getInstance();
        if (sm.isEnseignant()) return coursDAO.findByEnseignant(sm.getUtilisateurConnecte().getId());
        return coursDAO.findAll();
    }

    private JPanel createHeaderCell(String text, boolean isDay) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(isDay ? UIConstants.PRIMARY_DARK : new Color(245, 247, 255));
        p.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, isDay ? 13 : 11));
        lbl.setForeground(isDay ? Color.WHITE : UIConstants.TEXT_SECONDARY);
        p.add(lbl);
        return p;
    }

    private JPanel createCourseCell(List<Cours> coursList, int jourIdx, int heureIdx) {
        JPanel cell = new JPanel(new BorderLayout());
        cell.setBackground(((jourIdx + heureIdx) % 2 == 0) ? Color.WHITE : UIConstants.BG_TABLE_ALT);
        cell.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER, 1));

        if (!coursList.isEmpty()) {
            JPanel inner = new JPanel();
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            inner.setOpaque(false);
            inner.setBorder(new EmptyBorder(3, 4, 3, 4));

            for (Cours c : coursList) {
                JPanel courseTag = buildCourseTag(c);
                inner.add(courseTag);
                inner.add(Box.createVerticalStrut(2));
            }
            cell.add(inner, BorderLayout.NORTH);
        }

        // Double-clic pour ajouter/modifier
        cell.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SessionManager.getInstance().canManage()) {
                    CoursDialog dlg = new CoursDialog(
                        (Frame)SwingUtilities.getWindowAncestor(EmploiDuTempsPanel.this), null);
                    dlg.setVisible(true);
                    if (dlg.isSaved()) refresh();
                }
            }
        });

        return cell;
    }

    private JPanel buildCourseTag(Cours c) {
        Color bg = UIConstants.getCoursColor(c.getTypeCours());
        JPanel tag = new JPanel(new GridLayout(2, 1, 0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(bg.getRed(), bg.getGreen(), bg.getBlue(), 220));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tag.setOpaque(false);
        tag.setBorder(new EmptyBorder(2, 6, 2, 4));
        tag.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JLabel matiere = new JLabel(truncate(c.getMatiere(), 16));
        matiere.setFont(new Font("Segoe UI", Font.BOLD, 10));
        matiere.setForeground(Color.WHITE);

        String detail = (c.getSalleNumero() != null ? c.getSalleNumero() : "?");
        if (c.getClasseNom() != null) detail += " · " + c.getClasseNom();
        JLabel detailLbl = new JLabel(truncate(detail, 20));
        detailLbl.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        detailLbl.setForeground(new Color(220, 235, 255));

        tag.add(matiere);
        tag.add(detailLbl);

        // Menu contextuel
        tag.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3 || e.getClickCount() == 2) {
                    showCourseMenu(e, c);
                }
            }
        });
        tag.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return tag;
    }

    private void showCourseMenu(MouseEvent e, Cours c) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem info = new JMenuItem("ℹ Détails : " + c.getMatiere());
        info.setEnabled(false);
        info.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menu.add(info);
        menu.addSeparator();

        if (SessionManager.getInstance().canManage()) {
            JMenuItem edit = new JMenuItem("✏ Modifier");
            edit.addActionListener(ev -> {
                CoursDialog dlg = new CoursDialog((Frame)SwingUtilities.getWindowAncestor(this), c);
                dlg.setVisible(true);
                if (dlg.isSaved()) refresh();
            });
            menu.add(edit);

            JMenuItem del = new JMenuItem("🗑 Supprimer");
            del.setForeground(UIConstants.DANGER);
            del.addActionListener(ev -> {
                int r = JOptionPane.showConfirmDialog(this,
                    "Supprimer le cours « " + c.getMatiere() + " » ?", "Confirmer",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (r == JOptionPane.YES_OPTION) {
                    coursDAO.delete(c.getId());
                    refresh();
                }
            });
            menu.add(del);
        }

        menu.show(e.getComponent(), e.getX(), e.getY());
    }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() > max ? s.substring(0, max - 1) + "…" : s;
    }
}
