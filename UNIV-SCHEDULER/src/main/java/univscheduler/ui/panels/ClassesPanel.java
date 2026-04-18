package univscheduler.ui.panels;

import univscheduler.dao.ClasseDAO;
import univscheduler.model.Classe;
import univscheduler.util.UIConstants;
import univscheduler.ui.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class ClassesPanel extends JPanel implements MainFrame.Refreshable {

    private ClasseDAO classeDAO = new ClasseDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public ClassesPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));
        JLabel title = new JLabel("👥  Gestion des Classes");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);
        ModernButton addBtn = new ModernButton("+ Ajouter classe", UIConstants.ACCENT);
        addBtn.addActionListener(e -> showDialog(null));
        header.add(addBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Nom", "Filière", "Niveau"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(UIConstants.FONT_BODY);
        table.setRowHeight(36);
        table.setGridColor(UIConstants.BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(210, 228, 255));
        table.setAutoCreateRowSorter(true);
        JTableHeader h = table.getTableHeader();
        h.setFont(UIConstants.FONT_BOLD);
        h.setBackground(UIConstants.PRIMARY_DARK);
        h.setForeground(Color.WHITE);
        h.setPreferredSize(new Dimension(0, 38));
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : UIConstants.BG_TABLE_ALT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        });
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

    @Override public void refresh() {
        tableModel.setRowCount(0);
        for (Classe c : classeDAO.findAll()) {
            tableModel.addRow(new Object[]{c.getId(), c.getNom(), c.getFiliere(), "Licence " + c.getNiveau()});
        }
    }

    private void showDialog(Classe classe) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            classe == null ? "Ajouter classe" : "Modifier classe", true);
        dlg.setSize(380, 260);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(UIConstants.BG_MAIN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 4, 6, 4);

        JTextField nomField = new JTextField(classe != null ? classe.getNom() : "");
        JTextField filiereField = new JTextField(classe != null ? classe.getFiliere() : "Informatique");
        JSpinner niveauSpinner = new JSpinner(new SpinnerNumberModel(classe != null ? classe.getNiveau() : 1, 1, 5, 1));

        addField(panel, gbc, "Nom :", nomField, 0);
        addField(panel, gbc, "Filière :", filiereField, 1);
        addField(panel, gbc, "Niveau :", niveauSpinner, 2);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setOpaque(false);
        ModernButton save = new ModernButton("💾 Enregistrer", UIConstants.ACCENT);
        ModernButton cancel = ModernButton.secondary("Annuler");
        cancel.addActionListener(e -> dlg.dispose());
        save.addActionListener(e -> {
            if (nomField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Le nom est obligatoire.");
                return;
            }
            Classe c = classe != null ? classe : new Classe();
            c.setNom(nomField.getText().trim());
            c.setFiliere(filiereField.getText().trim());
            c.setNiveau((int) niveauSpinner.getValue());
            boolean ok = classe == null ? classeDAO.save(c) : classeDAO.update(c);
            if (ok) { dlg.dispose(); refresh(); }
            else JOptionPane.showMessageDialog(dlg, "Erreur lors de la sauvegarde.");
        });
        btnRow.add(cancel); btnRow.add(save);
        panel.add(btnRow, gbc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BOLD);
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        p.add(field, gbc);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        classeDAO.findAll().stream().filter(c -> c.getId() == id).findFirst().ifPresent(c -> showDialog(c));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String nom = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);
        int r = JOptionPane.showConfirmDialog(this, "Supprimer la classe « " + nom + " » ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) { classeDAO.delete(id); refresh(); }
    }
}
