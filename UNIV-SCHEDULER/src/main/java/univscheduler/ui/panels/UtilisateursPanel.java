package univscheduler.ui.panels;

import univscheduler.dao.UtilisateurDAO;
import univscheduler.model.Utilisateur;
import univscheduler.util.UIConstants;
import univscheduler.ui.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class UtilisateursPanel extends JPanel implements MainFrame.Refreshable {

    private UtilisateurDAO dao = new UtilisateurDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public UtilisateursPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JLabel title = new JLabel("👤  Gestion des Utilisateurs");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        ModernButton addBtn = new ModernButton("+ Ajouter utilisateur", UIConstants.ACCENT);
        addBtn.addActionListener(e -> showDialog(null));
        header.add(addBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Nom complet", "Email", "Rôle"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable();
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) editSelected();
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        footer.setOpaque(false);
        ModernButton editBtn = new ModernButton("✏ Modifier", UIConstants.PRIMARY);
        editBtn.addActionListener(e -> editSelected());
        ModernButton delBtn = ModernButton.danger("🗑 Supprimer");
        delBtn.addActionListener(e -> deleteSelected());
        footer.add(editBtn); footer.add(delBtn);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private void styleTable() {
        table.setFont(UIConstants.FONT_BODY); table.setRowHeight(36);
        table.setGridColor(UIConstants.BORDER); table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(210, 228, 255));
        table.setAutoCreateRowSorter(true);
        JTableHeader h = table.getTableHeader();
        h.setFont(UIConstants.FONT_BOLD); h.setBackground(UIConstants.PRIMARY_DARK);
        h.setForeground(Color.WHITE); h.setPreferredSize(new Dimension(0, 38));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        // Renderer rôle
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(UIConstants.FONT_BOLD);
                if (v != null && !sel) {
                    switch (v.toString()) {
                        case "ADMIN"        -> { lbl.setForeground(new Color(120, 0, 180)); lbl.setBackground(new Color(245, 230, 255)); }
                        case "GESTIONNAIRE" -> { lbl.setForeground(UIConstants.PRIMARY); lbl.setBackground(new Color(225, 240, 255)); }
                        case "ENSEIGNANT"   -> { lbl.setForeground(UIConstants.ACCENT);  lbl.setBackground(new Color(225, 248, 240)); }
                        case "ETUDIANT"     -> { lbl.setForeground(UIConstants.WARNING); lbl.setBackground(new Color(255, 248, 225)); }
                    }
                }
                return lbl;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : UIConstants.BG_TABLE_ALT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        });
    }

    @Override public void refresh() {
        tableModel.setRowCount(0);
        for (Utilisateur u : dao.findAll()) {
            tableModel.addRow(new Object[]{u.getId(), u.getNomComplet(), u.getEmail(), u.getRole()});
        }
    }

    private void showDialog(Utilisateur user) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            user == null ? "Ajouter utilisateur" : "Modifier utilisateur", true);
        dlg.setSize(420, 340);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(UIConstants.BG_MAIN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 4, 6, 4);

        JTextField nomField     = new JTextField(user != null ? user.getNom() : "");
        JTextField prenomField  = new JTextField(user != null ? user.getPrenom() : "");
        JTextField emailField   = new JTextField(user != null ? user.getEmail() : "");
        JPasswordField passField= new JPasswordField(user != null ? user.getMotDePasse() : "");
        JComboBox<String> roleBox = new JComboBox<>(UIConstants.ROLES);
        if (user != null) roleBox.setSelectedItem(user.getRole());

        addRow(panel, gbc, "Nom :", nomField, 0);
        addRow(panel, gbc, "Prénom :", prenomField, 1);
        addRow(panel, gbc, "Email :", emailField, 2);
        addRow(panel, gbc, "Mot de passe :", passField, 3);
        addRow(panel, gbc, "Rôle :", roleBox, 4);

        gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setOpaque(false);
        ModernButton save = new ModernButton("💾 Enregistrer", UIConstants.ACCENT);
        ModernButton cancel = ModernButton.secondary("Annuler");
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            if (nomField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Nom et email sont obligatoires."); return;
            }
            Utilisateur u = user != null ? user : new Utilisateur();
            u.setNom(nomField.getText().trim()); u.setPrenom(prenomField.getText().trim());
            u.setEmail(emailField.getText().trim()); u.setRole((String) roleBox.getSelectedItem());
            String pass = new String(passField.getPassword());
            if (!pass.isEmpty()) u.setMotDePasse(pass);
            boolean ok = user == null ? dao.save(u) : dao.update(u);
            if (ok) { dlg.dispose(); refresh(); }
            else JOptionPane.showMessageDialog(dlg, "Erreur (email déjà utilisé?).");
        });
        btnRow.add(cancel); btnRow.add(save);
        panel.add(btnRow, gbc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label); lbl.setFont(UIConstants.FONT_BOLD);
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        p.add(field, gbc);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        dao.findAll().stream().filter(u -> u.getId() == id).findFirst().ifPresent(u -> showDialog(u));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String nom = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);
        int r = JOptionPane.showConfirmDialog(this, "Supprimer « " + nom + " » ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) { dao.delete(id); refresh(); }
    }
}
