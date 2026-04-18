package univscheduler.ui.dialogs;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class SalleDialog extends JDialog {

    private boolean saved = false;
    private Salle salle;
    private SalleDAO salleDAO = new SalleDAO();
    private BatimentDAO batimentDAO = new BatimentDAO();

    private JTextField numeroField;
    private JSpinner capaciteSpinner, etageSpinner;
    private JComboBox<String> typeCombo;
    private JComboBox<Batiment> batimentCombo;
    private JTextField equipField;

    public SalleDialog(Frame parent, Salle salle) {
        super(parent, salle == null ? "Ajouter une salle" : "Modifier la salle", true);
        this.salle = salle;
        setSize(500, 450);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        if (salle != null) populate();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_MAIN);
        root.setBorder(new EmptyBorder(20, 24, 16, 24));

        JLabel title = new JLabel(salle == null ? "➕ Nouvelle salle" : "✏ Modifier salle");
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
        gbc.insets = new Insets(6, 4, 6, 8);

        numeroField = new JTextField();
        numeroField.setFont(UIConstants.FONT_BODY);

        capaciteSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 500, 5));
        etageSpinner    = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));

        typeCombo = new JComboBox<>(UIConstants.TYPES_SALLE);
        typeCombo.setFont(UIConstants.FONT_BODY);

        List<Batiment> batiments = batimentDAO.findAll();
        batimentCombo = new JComboBox<>(batiments.toArray(new Batiment[0]));
        batimentCombo.setFont(UIConstants.FONT_BODY);

        equipField = new JTextField();
        equipField.setFont(UIConstants.FONT_BODY);
        equipField.setToolTipText("Séparer les équipements par des virgules");

        int row = 0;
        addRow(form, gbc, "Numéro *", numeroField, row++);
        addRow(form, gbc, "Type *", typeCombo, row++);
        addRow(form, gbc, "Capacité *", capaciteSpinner, row++);
        addRow(form, gbc, "Bâtiment", batimentCombo, row++);
        addRow(form, gbc, "Étage", etageSpinner, row++);
        addRow(form, gbc, "Équipements", equipField, row++);

        JLabel hint = new JLabel("💡 Séparez les équipements par des virgules (ex: Vidéoprojecteur, Clim)");
        hint.setFont(UIConstants.FONT_SMALL);
        hint.setForeground(UIConstants.TEXT_SECONDARY);
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        form.add(hint, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(12, 0, 0, 0));

        ModernButton cancel = ModernButton.secondary("Annuler");
        cancel.addActionListener(e -> dispose());
        ModernButton save = new ModernButton("💾 Enregistrer", UIConstants.ACCENT);
        save.addActionListener(e -> save());

        btnPanel.add(cancel); btnPanel.add(save);

        root.add(title, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BOLD);
        p.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        p.add(field, gbc);
    }

    private void populate() {
        numeroField.setText(salle.getNumero());
        typeCombo.setSelectedItem(salle.getType());
        capaciteSpinner.setValue(salle.getCapacite());
        etageSpinner.setValue(salle.getEtage());
        equipField.setText(String.join(", ", salle.getEquipements()));
        for (int i = 0; i < batimentCombo.getItemCount(); i++) {
            if (batimentCombo.getItemAt(i).getId() == salle.getBatimentId()) {
                batimentCombo.setSelectedIndex(i); break;
            }
        }
    }

    private void save() {
        if (numeroField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le numéro est obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Salle s = salle != null ? salle : new Salle();
        s.setNumero(numeroField.getText().trim());
        s.setType((String) typeCombo.getSelectedItem());
        s.setCapacite((int) capaciteSpinner.getValue());
        s.setEtage((int) etageSpinner.getValue());
        if (batimentCombo.getSelectedItem() instanceof Batiment b) s.setBatimentId(b.getId());


        boolean ok = salle == null ? salleDAO.save(s) : salleDAO.update(s);
        if (ok) {
            // Récupérer l'ID si nouveau (pour les équipements)
            Salle salveRef;
            if (salle == null) {
                final String numRef = s.getNumero();
                List<Salle> all = salleDAO.findAll();
                salveRef = all.stream().filter(x -> x.getNumero().equals(numRef)).findFirst().orElse(s);
            } else {
                salveRef = s;
            }
            // Sauvegarder équipements
            salleDAO.supprimerEquipements(salveRef.getId());
            String eq = equipField.getText().trim();
            if (!eq.isEmpty()) {
                for (String e : eq.split(",")) {
                    String e2 = e.trim();
                    if (!e2.isEmpty()) salleDAO.ajouterEquipement(salveRef.getId(), e2);
                }
            }
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
