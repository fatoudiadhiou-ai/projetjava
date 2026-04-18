package univscheduler.ui;

import univscheduler.util.SessionManager;
import univscheduler.util.UIConstants;
import univscheduler.ui.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {

    private JPanel contentArea;
    private CardLayout cardLayout;
    private Map<String, JPanel> panels = new LinkedHashMap<>();
    private Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String currentPanel = "dashboard";

    public MainFrame() {
        setTitle("UNIV-SCHEDULER - " + SessionManager.getInstance().getUtilisateurConnecte().getNomComplet());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_MAIN);

        // Header
        root.add(buildHeader(), BorderLayout.NORTH);

        // Sidebar + Content
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UIConstants.BG_MAIN);
        body.add(buildSidebar(), BorderLayout.WEST);

        // Content area
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UIConstants.BG_MAIN);

        // Créer les panels selon le rôle
        addPanel("dashboard",     "📊 Tableau de bord",    new DashboardPanel());
        addPanel("cours",         "📅 Emplois du temps",   new EmploiDuTempsPanel());
        addPanel("salles",        "🏫 Salles",             new SallesPanel());
        addPanel("reservations",  "📝 Réservations",       new ReservationsPanel());

        SessionManager sm = SessionManager.getInstance();
        if (sm.canManage()) {
            addPanel("batiments", "🏢 Bâtiments",          new BatimentsPanel());
            addPanel("classes",   "👥 Classes",            new ClassesPanel());
        }
        if (sm.isAdmin()) {
            addPanel("utilisateurs", "👤 Utilisateurs",   new UtilisateursPanel());
        }

        body.add(contentArea, BorderLayout.CENTER);
        root.add(body, BorderLayout.CENTER);
        setContentPane(root);

        // Activer dashboard par défaut
        showPanel("dashboard");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UIConstants.PRIMARY_DARK);
        header.setPreferredSize(new Dimension(0, UIConstants.HEADER_HEIGHT));
        header.setBorder(new EmptyBorder(0, UIConstants.SIDEBAR_WIDTH, 0, 20));

        JLabel titleLbl = new JLabel("UNIV-SCHEDULER");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLbl.setForeground(Color.WHITE);
        titleLbl.setBorder(new EmptyBorder(0, 20, 0, 0));

        // Info utilisateur à droite
        SessionManager sm = SessionManager.getInstance();
        String roleLabel = switch (sm.getUtilisateurConnecte().getRole()) {
            case "ADMIN" -> "🔑 Administrateur";
            case "GESTIONNAIRE" -> "📋 Gestionnaire";
            case "ENSEIGNANT" -> "👨‍🏫 Enseignant";
            case "ETUDIANT" -> "🎓 Étudiant";
            default -> sm.getUtilisateurConnecte().getRole();
        };

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userInfo.setOpaque(false);

        JLabel nameLbl = new JLabel(sm.getUtilisateurConnecte().getNomComplet() + " · " + roleLabel);
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        nameLbl.setForeground(new Color(200, 215, 235));

        ModernButton logoutBtn = new ModernButton("Déconnexion", new Color(180, 40, 40));
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setPreferredSize(new Dimension(120, 32));
        logoutBtn.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "Confirmer la déconnexion ?", "Déconnexion",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                SessionManager.getInstance().logout();
                dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        });

        userInfo.add(nameLbl);
        userInfo.add(logoutBtn);

        header.add(titleLbl, BorderLayout.WEST);
        header.add(userInfo, BorderLayout.EAST);
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIConstants.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(new EmptyBorder(20, 0, 20, 0));

        // Logo section
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setOpaque(false);
        logoPanel.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel logo = new JLabel("🎓");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        // Navigation section
        JLabel navTitle = new JLabel("  NAVIGATION");
        navTitle.setFont(UIConstants.FONT_SIDEBAR_TITLE);
        navTitle.setForeground(new Color(100, 130, 170));
        navTitle.setBorder(new EmptyBorder(0, 20, 8, 0));
        sidebar.add(navTitle);

        // Les boutons sont ajoutés via addPanel()
        sidebar.add(Box.createVerticalGlue());

        // Version
        JLabel version = new JLabel("  v1.0 · UNIV-SCHEDULER");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(new Color(70, 100, 140));
        sidebar.add(version);

        // Garder référence pour ajouter boutons
        this.sidebarPanel = sidebar;
        this.navTitleComponent = navTitle;
        return sidebar;
    }

    private JPanel sidebarPanel;
    private Component navTitleComponent;

    private void addPanel(String key, String label, JPanel panel) {
        panels.put(key, panel);
        contentArea.add(panel, key);

        JButton btn = createNavButton(label, key);
        navButtons.put(key, btn);

        // Insérer avant le glue
        int idx = sidebarPanel.getComponentCount() - 2;
        sidebarPanel.add(btn, idx);
        sidebarPanel.add(Box.createVerticalStrut(4), idx + 1);
    }

    private JButton createNavButton(String label, String key) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (key.equals(currentPanel)) {
                    g2.setColor(new Color(255, 255, 255, 25));
                    g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 10, 10);
                    g2.setColor(UIConstants.ACCENT);
                    g2.fillRoundRect(0, 0, 4, getHeight(), 2, 2);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UIConstants.FONT_SIDEBAR);
        btn.setForeground(key.equals(currentPanel) ? Color.WHITE : UIConstants.TEXT_SIDEBAR);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 24, 10, 16));
        btn.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 44));
        btn.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 44));

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!key.equals(currentPanel)) btn.setForeground(Color.WHITE);
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!key.equals(currentPanel)) btn.setForeground(UIConstants.TEXT_SIDEBAR);
            }
        });
        btn.addActionListener(e -> showPanel(key));
        return btn;
    }

    public void showPanel(String key) {
        // Reset ancien
        if (navButtons.containsKey(currentPanel)) {
            navButtons.get(currentPanel).setForeground(UIConstants.TEXT_SIDEBAR);
        }
        currentPanel = key;
        // Activer nouveau
        if (navButtons.containsKey(key)) {
            navButtons.get(key).setForeground(Color.WHITE);
        }
        cardLayout.show(contentArea, key);
        sidebarPanel.repaint();

        // Rafraîchir le panel si possible
        JPanel p = panels.get(key);
        if (p instanceof Refreshable r) r.refresh();
    }

    public interface Refreshable { void refresh(); }
}
