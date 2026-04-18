package univscheduler.ui.dialogs;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReservationDialog extends JDialog {

    private boolean saved = false;
    private ReservationDAO reservDAO = new ReservationDAO();
    private SalleDAO salleDAO = new SalleDAO();

    private JComboBox<Salle> salleCombo;
    private JTextField dateField, motifField;
    private JComboBox<String> debutCombo, finCombo;

    public ReservationDialog(Frame parent) {
        super(parent, "Nouvelle réservation", true);
        setSize(480, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_MAIN);
        root.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel title = new JLabel("📝 Réserver une salle");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(16, 16, 16, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 4, 7, 8);

        // Salle
        List<Salle> salles = salleDAO.findAll();
        salleCombo = new JComboBox<>(salles.toArray(new Salle[0]));
        salleCombo.setFont(UIConstants.FONT_BODY);

        // Date
        dateField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dateField.setFont(UIConstants.FONT_BODY);
        dateField.setToolTipText("Format : YYYY-MM-DD");

        // Heures
        String[] heures = UIConstants.HEURES;
        String[] heuresFin = {"08:00","09:00","10:00","11:00","12:00","13:00","14:00","15:00","16:00","17:00","18:00","19:00","20:00"};
        debutCombo = new JComboBox<>(heures);
        finCombo   = new JComboBox<>(heuresFin);
        finCombo.setSelectedIndex(1);

        motifField = new JTextField();
        motifField.setFont(UIConstants.FONT_BODY);

        int row = 0;
        addRow(form, gbc, "Salle *", salleCombo, row++);
        addRow(form, gbc, "Date * (YYYY-MM-DD)", dateField, row++);
        addRow(form, gbc, "Heure début *", debutCombo, row++);
        addRow(form, gbc, "Heure fin *", finCombo, row++);
        addRow(form, gbc, "Motif", motifField, row++);

        // Info utilisateur
        SessionManager sm = SessionManager.getInstance();
        JLabel userInfo = new JLabel("Demandeur : " + sm.getUtilisateurConnecte().getNomComplet());
        userInfo.setFont(UIConstants.FONT_SMALL);
        userInfo.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        form.add(userInfo, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(12, 0, 0, 0));

        ModernButton cancel = ModernButton.secondary("Annuler");
        cancel.addActionListener(e -> dispose());
        ModernButton save = new ModernButton("💾 Réserver", UIConstants.ACCENT);
        save.addActionListener(e -> save());

        btnPanel.add(cancel); btnPanel.add(save);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.4;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BOLD);
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        p.add(field, gbc);
    }

    private void save() {
        String date = dateField.getText().trim();
        String debut = (String) debutCombo.getSelectedItem();
        String fin   = (String) finCombo.getSelectedItem();

        if (date.isEmpty()) { JOptionPane.showMessageDialog(this, "La date est obligatoire."); return; }
        if (debut.compareTo(fin) >= 0) { JOptionPane.showMessageDialog(this, "L'heure de fin doit être après l'heure de début."); return; }

        Salle salle = (Salle) salleCombo.getSelectedItem();
        if (salle == null) { JOptionPane.showMessageDialog(this, "Sélectionnez une salle."); return; }

        // Vérifier conflit
        if (reservDAO.hasConflitReservation(salle.getId(), date, debut, fin, 0)) {
            JOptionPane.showMessageDialog(this,
                "⚠ Cette salle est déjà réservée sur ce créneau !\nChoisissez un autre horaire ou une autre salle.",
                "Conflit de réservation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Reservation r = new Reservation();
        r.setSalleId(salle.getId());
        r.setUtilisateurId(SessionManager.getInstance().getUtilisateurConnecte().getId());
        r.setDateReservation(date);
        r.setHeureDebut(debut);
        r.setHeureFin(fin);
        r.setMotif(motifField.getText().trim());
        r.setStatut("CONFIRMEE");

        if (reservDAO.save(r)) {
            saved = true;
            JOptionPane.showMessageDialog(this, "✅ Réservation confirmée !", "Succès", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
