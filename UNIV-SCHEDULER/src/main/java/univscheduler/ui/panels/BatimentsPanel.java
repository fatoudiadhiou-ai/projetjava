package univscheduler.ui.panels;

import univscheduler.dao.BatimentDAO;
import univscheduler.model.Batiment;
import univscheduler.util.UIConstants;
import univscheduler.ui.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class BatimentsPanel extends JPanel implements MainFrame.Refreshable {

    private BatimentDAO batimentDAO = new BatimentDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public BatimentsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("🏢  Gestion des Bâtiments");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        ModernButton addBtn = new ModernButton("+ Ajouter bâtiment", UIConstants.ACCENT);
        addBtn.addActionListener(e -> showDialog(null));
        header.add(addBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Nom", "Localisation", "Nb Étages"};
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
    }

    @Override public void refresh() {
        tableModel.setRowCount(0);
        for (Batiment b : batimentDAO.findAll()) {
            tableModel.addRow(new Object[]{b.getId(), b.getNom(), b.getLocalisation(), b.getNbEtages() + " étage(s)"});
        }
    }

    private void showDialog(Batiment bat) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            bat == null ? "Ajouter bâtiment" : "Modifier bâtiment", true);
        dlg.setSize(400, 300);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(UIConstants.BG_MAIN);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 4, 6, 4);

        JTextField nomField = new JTextField(bat != null ? bat.getNom() : "");
        JTextField locField = new JTextField(bat != null ? bat.getLocalisation() : "");
        JSpinner etagesSpinner = new JSpinner(new SpinnerNumberModel(bat != null ? bat.getNbEtages() : 1, 0, 20, 1));

        addField(panel, gbc, "Nom :", nomField, 0);
        addField(panel, gbc, "Localisation :", locField, 1);
        addField(panel, gbc, "Nb Étages :", etagesSpinner, 2);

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
            Batiment b = bat != null ? bat : new Batiment();
            b.setNom(nomField.getText().trim());
            b.setLocalisation(locField.getText().trim());
            b.setNbEtages((int) etagesSpinner.getValue());
            boolean ok = bat == null ? batimentDAO.save(b) : batimentDAO.update(b);
            if (ok) { dlg.dispose(); refresh(); }
            else JOptionPane.showMessageDialog(dlg, "Erreur lors de la sauvegarde.");
        });
        btnRow.add(cancel); btnRow.add(save);
        panel.add(btnRow, gbc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    private void addField(JPanel p, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BOLD);
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        p.add(field, gbc);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        batimentDAO.findAll().stream().filter(b -> b.getId() == id).findFirst()
            .ifPresent(b -> showDialog(b));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String nom = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);
        int r = JOptionPane.showConfirmDialog(this, "Supprimer « " + nom + " » ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) { batimentDAO.delete(id); refresh(); }
    }
}
