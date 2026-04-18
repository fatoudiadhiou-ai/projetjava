package univscheduler.ui.panels;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.*;
import univscheduler.ui.dialogs.ReservationDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class ReservationsPanel extends JPanel implements MainFrame.Refreshable {

    private ReservationDAO reservDAO = new ReservationDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public ReservationsPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("📝  Réservations ponctuelles");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        ModernButton addBtn = new ModernButton("+ Nouvelle réservation", UIConstants.ACCENT);
        addBtn.addActionListener(e -> {
            ReservationDialog dlg = new ReservationDialog((Frame) SwingUtilities.getWindowAncestor(this));
            dlg.setVisible(true);
            if (dlg.isSaved()) refresh();
        });
        toolbar.add(addBtn);
        header.add(toolbar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = {"ID", "Salle", "Demandeur", "Date", "Début", "Fin", "Motif", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        styleTable();

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIConstants.BORDER));
        add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        footer.setOpaque(false);

        if (SessionManager.getInstance().canManage()) {
            ModernButton confirmBtn = ModernButton.success("✅ Confirmer");
            confirmBtn.addActionListener(e -> updateStatut("CONFIRMEE"));

            ModernButton annulerBtn = ModernButton.danger("❌ Annuler");
            annulerBtn.addActionListener(e -> updateStatut("ANNULEE"));

            footer.add(confirmBtn);
            footer.add(annulerBtn);
        }

        ModernButton deleteBtn = ModernButton.danger("🗑 Supprimer");
        deleteBtn.addActionListener(e -> deleteReservation());
        footer.add(deleteBtn);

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

        // Masquer ID
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);

        // Renderer statut
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(UIConstants.FONT_BOLD);
                if (v != null && !sel) {
                    switch (v.toString()) {
                        case "CONFIRMEE" -> { lbl.setForeground(UIConstants.SUCCESS); lbl.setBackground(new Color(230, 250, 235)); }
                        case "ANNULEE"   -> { lbl.setForeground(UIConstants.DANGER);  lbl.setBackground(new Color(255, 235, 235)); }
                        default          -> { lbl.setForeground(UIConstants.WARNING); lbl.setBackground(new Color(255, 248, 225)); }
                    }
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
    }

    @Override public void refresh() {
        tableModel.setRowCount(0);
        SessionManager sm = SessionManager.getInstance();
        List<Reservation> list;
        if (sm.canManage() || sm.isAdmin()) {
            list = reservDAO.findAll();
        } else {
            list = reservDAO.findByUtilisateur(sm.getUtilisateurConnecte().getId());
        }
        for (Reservation r : list) {
            tableModel.addRow(new Object[]{
                r.getId(), r.getSalleNumero(), r.getUtilisateurNom(),
                r.getDateReservation(), r.getHeureDebut(), r.getHeureFin(),
                r.getMotif(), r.getStatut()
            });
        }
    }

    private void updateStatut(String statut) {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une réservation."); return; }
        int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
        reservDAO.updateStatut(id, statut);
        refresh();
    }

    private void deleteReservation() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une réservation."); return; }
        int r = JOptionPane.showConfirmDialog(this, "Supprimer cette réservation ?", "Confirmer",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(table.convertRowIndexToModel(row), 0);
            reservDAO.delete(id);
            refresh();
        }
    }
}
