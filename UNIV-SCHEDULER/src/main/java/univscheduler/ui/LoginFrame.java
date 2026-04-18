package univscheduler.ui;

import univscheduler.dao.UtilisateurDAO;
import univscheduler.model.Utilisateur;
import univscheduler.util.SessionManager;
import univscheduler.util.UIConstants;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private UtilisateurDAO dao = new UtilisateurDAO();

    public LoginFrame() {
        setTitle("UNIV-SCHEDULER - Connexion");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 580);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_SIDEBAR);

        // Panneau gauche - branding
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(UIConstants.BG_SIDEBAR);
        left.setPreferredSize(new Dimension(380, 580));
        left.setBorder(new EmptyBorder(40, 40, 40, 40));

        JPanel leftContent = new JPanel();
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));
        leftContent.setOpaque(false);

        // Logo / icon
        JLabel icon = new JLabel("🎓", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("UNIV-SCHEDULER");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("<html><div style='text-align:center'>Gestion Intelligente des Salles<br>et des Emplois du Temps</div></html>");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(180, 200, 230));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(200, 1));
        sep.setForeground(new Color(60, 100, 160));
        sep.setBackground(new Color(60, 100, 160));

        JLabel features = new JLabel("<html><div style='color:#b4c8e6; font-size:12px; line-height:1.7'>" +
            "✓ Gestion des salles et bâtiments<br>" +
            "✓ Emplois du temps dynamiques<br>" +
            "✓ Détection automatique des conflits<br>" +
            "✓ Réservations ponctuelles<br>" +
            "✓ Tableau de bord statistiques" +
            "</div></html>");
        features.setAlignmentX(Component.CENTER_ALIGNMENT);
        features.setBorder(new EmptyBorder(10, 0, 0, 0));

        leftContent.add(icon);
        leftContent.add(Box.createVerticalStrut(16));
        leftContent.add(appName);
        leftContent.add(Box.createVerticalStrut(10));
        leftContent.add(subtitle);
        leftContent.add(Box.createVerticalStrut(20));
        leftContent.add(sep);
        leftContent.add(Box.createVerticalStrut(16));
        leftContent.add(features);

        left.add(leftContent);

        // Panneau droit - formulaire
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UIConstants.BG_MAIN);
        right.setBorder(new EmptyBorder(40, 50, 40, 50));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JLabel title = new JLabel("Connexion");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel desc = new JLabel("Entrez vos identifiants pour continuer");
        desc.setFont(UIConstants.FONT_BODY);
        desc.setForeground(UIConstants.TEXT_SECONDARY);
        desc.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Email
        JLabel emailLbl = new JLabel("Adresse email");
        emailLbl.setFont(UIConstants.FONT_BOLD);
        emailLbl.setForeground(UIConstants.TEXT_PRIMARY);
        emailLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        emailField = createTextField("exemple@univ.sn");
        emailField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Mot de passe
        JLabel passLbl = new JLabel("Mot de passe");
        passLbl.setFont(UIConstants.FONT_BOLD);
        passLbl.setForeground(UIConstants.TEXT_PRIMARY);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField = new JPasswordField();
        styleTextField(passwordField);
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Message d'erreur
        messageLabel = new JLabel(" ");
        messageLabel.setFont(UIConstants.FONT_SMALL);
        messageLabel.setForeground(UIConstants.DANGER);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bouton connexion
        ModernButton loginBtn = new ModernButton("  Se connecter  ", UIConstants.PRIMARY);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(300, 42));
        loginBtn.setMaximumSize(new Dimension(300, 42));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> login());

        // Comptes démo
        JPanel demoPanel = new RoundedPanel(8, new Color(235, 240, 255));
        demoPanel.setLayout(new BoxLayout(demoPanel, BoxLayout.Y_AXIS));
        demoPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        demoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        demoPanel.setMaximumSize(new Dimension(300, 120));

        JLabel demoTitle = new JLabel("Comptes de démonstration :");
        demoTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        demoTitle.setForeground(UIConstants.PRIMARY);

        JLabel demo1 = createDemoLabel("👤 Admin", "admin@univ.sn", "admin123");
        JLabel demo2 = createDemoLabel("📋 Gestionnaire", "mdiallo@univ.sn", "pass123");
        JLabel demo3 = createDemoLabel("👨‍🏫 Enseignant", "fndiaye@univ.sn", "pass123");
        JLabel demo4 = createDemoLabel("🎓 Étudiant", "asow@univ.sn", "pass123");

        demoPanel.add(demoTitle);
        demoPanel.add(Box.createVerticalStrut(4));
        demoPanel.add(demo1); demoPanel.add(demo2);
        demoPanel.add(demo3); demoPanel.add(demo4);

        // Raccourcis clics pour remplir
        for (JLabel lbl : new JLabel[]{demo1, demo2, demo3, demo4}) {
            lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lbl.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    String[] parts = lbl.getToolTipText().split("\\|");
                    emailField.setText(parts[0]);
                    passwordField.setText(parts[1]);
                }
            });
        }

        // Action Enter
        passwordField.addActionListener(e -> login());
        emailField.addActionListener(e -> passwordField.requestFocus());

        form.add(title);
        form.add(Box.createVerticalStrut(6));
        form.add(desc);
        form.add(Box.createVerticalStrut(28));
        form.add(emailLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(emailField);
        form.add(Box.createVerticalStrut(16));
        form.add(passLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(8));
        form.add(messageLabel);
        form.add(Box.createVerticalStrut(16));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(20));
        form.add(demoPanel);

        right.add(form);

        root.add(left, BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);

        setContentPane(root);
    }

    private void login() {
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs.");
            return;
        }

        Utilisateur user = dao.authentifier(email, pass);
        if (user != null) {
            SessionManager.getInstance().setUtilisateurConnecte(user);
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
        } else {
            messageLabel.setText("Email ou mot de passe incorrect.");
            passwordField.setText("");
            passwordField.requestFocus();
        }
    }

    private JTextField createTextField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(160, 170, 190));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        styleTextField(f);
        return f;
    }

    private void styleTextField(JTextField f) {
        f.setFont(UIConstants.FONT_BODY);
        f.setPreferredSize(new Dimension(300, 42));
        f.setMaximumSize(new Dimension(300, 42));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setBackground(Color.WHITE);
    }

    private JLabel createDemoLabel(String role, String email, String pass) {
        JLabel l = new JLabel(role + " : " + email + " / " + pass);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(UIConstants.TEXT_SECONDARY);
        l.setToolTipText(email + "|" + pass);
        return l;
    }
}
