package univscheduler.ui.panels;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.*;
import univscheduler.ui.dialogs.SalleDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class SallesPanel extends JPanel implements MainFrame.Refreshable {

    private SalleDAO salleDAO = new SalleDAO();
    private BatimentDAO batimentDAO = new BatimentDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JComboBox<String> typeFilter;

    public SallesPanel() {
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

        JLabel title = new JLabel("🏫  Gestion des Salles");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        searchField = new JTextField(14);
        searchField.setFont(UIConstants.FONT_BODY);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(6, 10, 6, 10)));
        searchField.putClientProperty("JTextField.placeholderText", "Rechercher...");
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTable(); }
        });

        typeFilter = new JComboBox<>(new String[]{"Tous", "TD", "TP", "AMPHI", "REUNION"});
        typeFilter.setFont(UIConstants.FONT_BODY);
        typeFilter.setPreferredSize(new Dimension(110, 34));
        typeFilter.addActionListener(e -> filterTable());

        toolbar.add(new JLabel("Type :"));
        toolbar.add(typeFilter);
        toolbar.add(searchField);

        if (SessionManager.getInstance().canManage()) {
            ModernButton addBtn = new ModernButton("+ Ajouter salle", UIConstants.ACCENT);
            addBtn.addActionListener(e -> openDialog(null));
            toolbar.add(addBtn);
        }

        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Numéro", "Type", "Capacité", "Bâtiment", "Étage", "Équipements"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Integer.class : String.class; }
        };

        table = new JTable(tableModel);
        styleTable();

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SessionManager.getInstance().canManage()) {
                    int row = table.getSelectedRow();
                    if (row < 0) return;
                    int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
                    List<Salle> salles = salleDAO.findAll();
                    salles.stream().filter(s -> s.getId() == id).findFirst().ifPresent(s -> openDialog(s));
                }
            }
            @Override public void mousePressed(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (e.isPopupTrigger()) showPopup(e);
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        scroll.setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        // Pied
        JPanel footer = buildFooter();
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        footer.setOpaque(false);

        if (SessionManager.getInstance().canManage()) {
            ModernButton editBtn = new ModernButton("✏ Modifier", UIConstants.PRIMARY);
            editBtn.addActionListener(e -> {
                int row = table.getSelectedRow();
                if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une salle."); return; }
                int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
                salleDAO.findAll().stream().filter(s -> s.getId() == id).findFirst()
                    .ifPresent(s -> openDialog(s));
            });

            ModernButton delBtn = ModernButton.danger("🗑 Supprimer");
            delBtn.addActionListener(e -> deleteSalle());

            footer.add(editBtn);
            footer.add(delBtn);
        }
        return footer;
    }

    private void styleTable() {
        table.setFont(UIConstants.FONT_BODY);
        table.setRowHeight(36);
        table.setGridColor(UIConstants.BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(210, 228, 255));
        table.setSelectionForeground(UIConstants.TEXT_PRIMARY);
        table.setFocusable(false);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(UIConstants.FONT_BOLD);
        header.setBackground(UIConstants.PRIMARY_DARK);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        // Masquer colonne ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        // Rendu coloré pour le type
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                if (!sel && v != null) {
                    lbl.setBackground(new Color(UIConstants.getSalleTypeColor(v.toString()).getRed(),
                        UIConstants.getSalleTypeColor(v.toString()).getGreen(),
                        UIConstants.getSalleTypeColor(v.toString()).getBlue(), 30));
                    lbl.setForeground(UIConstants.getSalleTypeColor(v.toString()));
                    lbl.setFont(UIConstants.FONT_BOLD);
                }
                return lbl;
            }
        });

        // Alternance lignes
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? Color.WHITE : UIConstants.BG_TABLE_ALT);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return comp;
            }
        });
        // Réappliquer le renderer de type après l'alternance
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBorder(new EmptyBorder(4, 8, 4, 8));
                if (v != null) {
                    Color tc = UIConstants.getSalleTypeColor(v.toString());
                    if (!sel) {
                        lbl.setBackground(new Color(tc.getRed(), tc.getGreen(), tc.getBlue(), 25));
                        lbl.setForeground(tc);
                        lbl.setFont(UIConstants.FONT_BOLD);
                    }
                }
                return lbl;
            }
        });
    }

    @Override public void refresh() { loadSalles(salleDAO.findAll()); }

    private void loadSalles(List<Salle> salles) {
        tableModel.setRowCount(0);
        for (Salle s : salles) {
            tableModel.addRow(new Object[]{
                s.getId(), s.getNumero(), s.getType(), s.getCapacite() + " places",
                s.getBatimentNom() != null ? s.getBatimentNom() : "-",
                "Étage " + s.getEtage(),
                s.getEquipementsString()
            });
        }
    }

    private void filterTable() {
        String search = searchField.getText().toLowerCase();
        String type = (String) typeFilter.getSelectedItem();
        List<Salle> salles = salleDAO.findAll();
        salles.removeIf(s -> {
            boolean matchType = "Tous".equals(type) || type.equals(s.getType());
            boolean matchSearch = search.isEmpty()
                || s.getNumero().toLowerCase().contains(search)
                || (s.getBatimentNom() != null && s.getBatimentNom().toLowerCase().contains(search))
                || s.getEquipementsString().toLowerCase().contains(search);
            return !matchType || !matchSearch;
        });
        loadSalles(salles);
    }

    private void openDialog(Salle salle) {
        SalleDialog dlg = new SalleDialog((Frame) SwingUtilities.getWindowAncestor(this), salle);
        dlg.setVisible(true);
        if (dlg.isSaved()) refresh();
    }

    private void deleteSalle() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une salle."); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        String num = (String) tableModel.getValueAt(table.convertRowIndexToModel(row), 1);
        int r = JOptionPane.showConfirmDialog(this,
            "Supprimer la salle « " + num + " » ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            salleDAO.delete(id);
            refresh();
        }
    }

    private void showPopup(MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        if (row < 0) return;
        table.setRowSelectionInterval(row, row);
        if (!SessionManager.getInstance().canManage()) return;
        JPopupMenu menu = new JPopupMenu();
        JMenuItem edit = new JMenuItem("✏ Modifier");
        edit.addActionListener(ev -> {
            int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
            salleDAO.findAll().stream().filter(s -> s.getId() == id).findFirst().ifPresent(s -> openDialog(s));
        });
        JMenuItem del = new JMenuItem("🗑 Supprimer");
        del.addActionListener(ev -> deleteSalle());
        menu.add(edit); menu.add(del);
        menu.show(e.getComponent(), e.getX(), e.getY());
    }
}
