package univscheduler.ui.dialogs;

import univscheduler.dao.*;
import univscheduler.model.*;
import univscheduler.util.*;
import univscheduler.ui.ModernButton;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.List;

public class CoursDialog extends JDialog {

    private boolean saved = false;
    private Cours cours;
    private CoursDAO coursDAO = new CoursDAO();
    private SalleDAO salleDAO = new SalleDAO();
    private ClasseDAO classeDAO = new ClasseDAO();
    private UtilisateurDAO userDAO = new UtilisateurDAO();

    private JTextField matiereField;
    private JComboBox<Utilisateur> enseignantCombo;
    private JComboBox<Classe> classeCombo;
    private JComboBox<Salle> salleCombo;
    private JComboBox<String> jourCombo, heureCombo, typeCours;
    private JSpinner dureeSpinner;
    private JPanel conflitsPanel;

    public CoursDialog(Frame parent, Cours cours) {
        super(parent, cours == null ? "Ajouter un cours" : "Modifier le cours", true);
        this.cours = cours;
        setSize(560, 560);
        setLocationRelativeTo(parent);
        setResizable(false);
        buildUI();
        if (cours != null) populate();
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_MAIN);
        root.setBorder(new EmptyBorder(20, 24, 16, 24));

        // Titre
        JLabel title = new JLabel(cours == null ? "➕ Nouveau cours" : "✏ Modifier cours");
        title.setFont(UIConstants.FONT_TITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        title.setBorder(new EmptyBorder(0, 0, 16, 0));

        // Formulaire
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIConstants.BORDER, 1, true),
            new EmptyBorder(16, 16, 16, 16)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 8);

        matiereField = new JTextField();
        matiereField.setFont(UIConstants.FONT_BODY);

        List<Utilisateur> enseignants = userDAO.findByRole("ENSEIGNANT");
        enseignantCombo = new JComboBox<>(enseignants.toArray(new Utilisateur[0]));
        enseignantCombo.setFont(UIConstants.FONT_BODY);

        List<Classe> classes = classeDAO.findAll();
        classeCombo = new JComboBox<>(classes.toArray(new Classe[0]));
        classeCombo.setFont(UIConstants.FONT_BODY);

        List<Salle> salles = salleDAO.findAll();
        salleCombo = new JComboBox<>(salles.toArray(new Salle[0]));
        salleCombo.setFont(UIConstants.FONT_BODY);

        jourCombo = new JComboBox<>(UIConstants.JOURS);
        jourCombo.setFont(UIConstants.FONT_BODY);

        heureCombo = new JComboBox<>(UIConstants.HEURES);
        heureCombo.setFont(UIConstants.FONT_BODY);

        dureeSpinner = new JSpinner(new SpinnerNumberModel(2, 1, 8, 1));
        dureeSpinner.setFont(UIConstants.FONT_BODY);

        typeCours = new JComboBox<>(new String[]{"CM", "TD", "TP", "Examen"});
        typeCours.setFont(UIConstants.FONT_BODY);

        // Vérification conflits en temps réel
        ActionListener conflitListener = e -> checkConflits();
        jourCombo.addActionListener(conflitListener);
        heureCombo.addActionListener(conflitListener);
        salleCombo.addActionListener(conflitListener);
        enseignantCombo.addActionListener(conflitListener);
        dureeSpinner.addChangeListener(e -> checkConflits());

        int row = 0;
        addFormRow(form, gbc, "Matière *", matiereField, row++);
        addFormRow(form, gbc, "Type de cours", typeCours, row++);
        addFormRow(form, gbc, "Enseignant", enseignantCombo, row++);
        addFormRow(form, gbc, "Classe *", classeCombo, row++);
        addFormRow(form, gbc, "Salle *", salleCombo, row++);
        addFormRow(form, gbc, "Jour *", jourCombo, row++);
        addFormRow(form, gbc, "Heure début *", heureCombo, row++);
        addFormRow(form, gbc, "Durée (h) *", dureeSpinner, row++);

        // Panel conflits
        conflitsPanel = new JPanel();
        conflitsPanel.setLayout(new BoxLayout(conflitsPanel, BoxLayout.Y_AXIS));
        conflitsPanel.setBackground(new Color(255, 245, 225));
        conflitsPanel.setBorder(new EmptyBorder(8, 10, 8, 10));
        conflitsPanel.setVisible(false);

        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 2;
        form.add(conflitsPanel, gbc);

        // Boutons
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

    private void addFormRow(JPanel panel, GridBagConstraints gbc, String label, JComponent field, int row) {
        gbc.gridy = row; gbc.gridx = 0; gbc.gridwidth = 1; gbc.weightx = 0.35;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BOLD);
        lbl.setForeground(UIConstants.TEXT_PRIMARY);
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(field, gbc);
    }

    private void populate() {
        matiereField.setText(cours.getMatiere());
        typeCours.setSelectedItem(cours.getTypeCours());
        jourCombo.setSelectedItem(cours.getJour());
        heureCombo.setSelectedItem(cours.getHeureDebut());
        dureeSpinner.setValue(cours.getDuree());

        for (int i = 0; i < enseignantCombo.getItemCount(); i++) {
            if (enseignantCombo.getItemAt(i).getId() == cours.getEnseignantId()) {
                enseignantCombo.setSelectedIndex(i); break;
            }
        }
        for (int i = 0; i < classeCombo.getItemCount(); i++) {
            if (classeCombo.getItemAt(i).getId() == cours.getClasseId()) {
                classeCombo.setSelectedIndex(i); break;
            }
        }
        for (int i = 0; i < salleCombo.getItemCount(); i++) {
            if (salleCombo.getItemAt(i).getId() == cours.getSalleId()) {
                salleCombo.setSelectedIndex(i); break;
            }
        }
    }

    private void checkConflits() {
        conflitsPanel.removeAll();
        Cours temp = buildCours();
        List<String> conflits = coursDAO.detecterConflits(temp);
        if (conflits.isEmpty()) {
            conflitsPanel.setVisible(false);
        } else {
            conflitsPanel.setVisible(true);
            JLabel title = new JLabel("⚠ Conflits détectés :");
            title.setFont(UIConstants.FONT_BOLD);
            title.setForeground(new Color(180, 100, 0));
            conflitsPanel.add(title);
            for (String c : conflits) {
                JLabel lbl = new JLabel(c);
                lbl.setFont(UIConstants.FONT_SMALL);
                lbl.setForeground(UIConstants.DANGER);
                conflitsPanel.add(lbl);
            }
        }
        revalidate(); repaint();
    }

    private Cours buildCours() {
        Cours c = new Cours();
        c.setId(cours != null ? cours.getId() : 0);
        c.setMatiere(matiereField.getText());
        c.setTypeCours((String) typeCours.getSelectedItem());
        c.setJour((String) jourCombo.getSelectedItem());
        c.setHeureDebut((String) heureCombo.getSelectedItem());
        c.setDuree((int) dureeSpinner.getValue());
        if (enseignantCombo.getSelectedItem() instanceof Utilisateur u) c.setEnseignantId(u.getId());
        if (classeCombo.getSelectedItem() instanceof Classe cl) c.setClasseId(cl.getId());
        if (salleCombo.getSelectedItem() instanceof Salle s) c.setSalleId(s.getId());
        return c;
    }

    private void save() {
        if (matiereField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "La matière est obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cours c = buildCours();
        List<String> conflits = coursDAO.detecterConflits(c);
        if (!conflits.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(this,
                "Des conflits ont été détectés :\n" + String.join("\n", conflits) + "\n\nEnregistrer quand même ?",
                "Conflits détectés", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) return;
        }

        boolean ok = cours == null ? coursDAO.save(c) : coursDAO.update(c);
        if (ok) {
            saved = true;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de la sauvegarde.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
}
