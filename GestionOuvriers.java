import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class GestionOuvriers {

    // Persistance : nom du fichier
    private static final String STORAGE_FILE = "ouvriers.dat";

    // Modèle en mémoire
    private java.util.List<Ouvrier> ouvriers;

    // Composants Swing
    private JFrame frame;
    private JTable table;

    // Champs du formulaire
    private JTextField tfNom, tfMatricule, tfSalaire, tfDureeContrat, tfSpecifique;
    private JComboBox<String> cbType;
    private JTextField tfRecherche;

    public
    GestionOuvriers() {
        ouvriers = new ArrayList<>();
        createAndShowGUI();
        loadFromFile(); // charge automatiquement si le fichier existe
        refreshTable();
    }

    private void createAndShowGUI() {
        frame = new JFrame("Gestion des ouvriers - Mini projet");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 520);
        frame.setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(8,8));
        main.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        frame.setContentPane(main);

        // ---- Left: form ----
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(320, 0));

        left.add(new JLabel("Formulaire Ouvrier"));
        left.add(Box.createVerticalStrut(6));

        tfNom = new JTextField();
        tfMatricule = new JTextField();
        tfSalaire = new JTextField();
        tfDureeContrat = new JTextField();
        tfSpecifique = new JTextField();

        cbType = new JComboBox<>(new String[] {"Macon", "Menuisier", "Electricien", "Plombier"});
        cbType.addActionListener(_ -> updateLabelSpecifique());

        left.add(new JLabel("Nom :")); left.add(tfNom);
        left.add(new JLabel("Matricule (entier) :")); left.add(tfMatricule);
        left.add(new JLabel("Salaire (double) :")); left.add(tfSalaire);
        left.add(new JLabel("Duree contrat (mois) :")); left.add(tfDureeContrat);
        left.add(new JLabel("Spécialité :")); left.add(cbType);
        left.add(new JLabel(getLabelSpecifiqueForType((String) Objects.requireNonNull(cbType.getSelectedItem())) + " :")); left.add(tfSpecifique);

        left.add(Box.createVerticalStrut(8));

        JPanel btnPanel = new JPanel(new GridLayout(1,3,4,4));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");

        btnPanel.add(btnAjouter); btnPanel.add(btnModifier); btnPanel.add(btnSupprimer);
        left.add(btnPanel);

        left.add(Box.createVerticalStrut(8));
        JButton btnSave = new JButton("Sauvegarder");
        JButton btnLoad = new JButton("Charger");
        left.add(btnSave); left.add(btnLoad);

        left.add(Box.createVerticalStrut(12));
        left.add(new JLabel("Rechercher par nom ou matricule :"));
        tfRecherche = new JTextField();
        left.add(tfRecherche);
        JButton btnRecherche = new JButton("Rechercher");
        left.add(btnRecherche);
        JButton btnReset = new JButton("Réinitialiser");
        left.add(btnReset);

        main.add(left, BorderLayout.WEST);

        // ---- Right: table ----
        String[] cols = {"Matricule", "Nom", "Spécialité", "Salaire", "Duree (mois)", "Attribut spécifique"};
        DefaultTableModel tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane sp = new JScrollPane(table);
        main.add(sp, BorderLayout.CENTER);

        // ---- Actions ----
        btnAjouter.addActionListener(_ -> ajouterOuvrier());
        btnModifier.addActionListener(_ -> modifierOuvrier());
        btnSupprimer.addActionListener(_ -> supprimerOuvrier());
        btnSave.addActionListener(_ -> saveToFile());
        btnLoad.addActionListener(_ -> { loadFromFile(); refreshTable(); });
        btnRecherche.addActionListener(_ -> rechercher());
        btnReset.addActionListener(_ -> { tfRecherche.setText(""); refreshTable(); });

        // Double-clic sur table -> remplir le formulaire pour édition
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) remplirFormDepuisSelection();
            }
        });

        frame.setVisible(true);
    }

    private void updateLabelSpecifique() {
        String labelText = getLabelSpecifiqueForType((String) Objects.requireNonNull(cbType.getSelectedItem())) + " :";
        tfSpecifique.setToolTipText(labelText);
    }

    private String getLabelSpecifiqueForType(String type) {
        return switch (type) {
            case "Macon" -> "Taux horaire";
            case "Menuisier" -> "Type de bois";
            case "Electricien" -> "Niveau tension";
            case "Plombier" -> "Zone intervention";
            default -> "Attribut";
        };
    }

    /* =======================
       OPERATIONS CRUD
       ======================= */

    private void ajouterOuvrier() {
        try {
            String nom = tfNom.getText().trim();
            int matricule = Integer.parseInt(tfMatricule.getText().trim());
            double salaire = Double.parseDouble(tfSalaire.getText().trim());
            int duree = Integer.parseInt(tfDureeContrat.getText().trim());
            String type = (String) cbType.getSelectedItem();
            String spec = tfSpecifique.getText().trim();

            if (nom.isEmpty()) { showError("Le nom est requis."); return; }

            // vérifier unicité matricule
            for (Ouvrier o : ouvriers) {
                if (o.getMatricule() == matricule) {
                    showError("Un ouvrier avec ce matricule existe déjà.");
                    return;
                }
            }

            assert type != null;
            Ouvrier o = createOuvrierFromFields(type, nom, matricule, salaire, duree, spec);
            ouvriers.add(o);
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Matricule, salaire et durée doivent être des nombres valides.");
        } catch (Exception ex) {
            showError("Erreur lors de l'ajout : " + ex.getMessage());
        }
    }

    private void modifierOuvrier() {
        int row = table.getSelectedRow();
        if (row == -1) { showError("Sélectionne d'abord l'ouvrier à modifier (clic sur la ligne)."); return; }

        try {
            String nom = tfNom.getText().trim();
            int matricule = Integer.parseInt(tfMatricule.getText().trim());
            double salaire = Double.parseDouble(tfSalaire.getText().trim());
            int duree = Integer.parseInt(tfDureeContrat.getText().trim());
            String type = (String) cbType.getSelectedItem();
            String spec = tfSpecifique.getText().trim();

            if (nom.isEmpty()) { showError("Le nom est requis."); return; }

            Ouvrier original = ouvriers.get(row);

            // Si l'utilisateur change de matricule, vérifier unicité
            if (matricule != original.getMatricule()) {
                for (Ouvrier o : ouvriers) if (o.getMatricule() == matricule) {
                    showError("Un autre ouvrier utilise déjà ce matricule.");
                    return;
                }
            }

            // Si le type change, remplacer l'objet
            if (!original.getSpecialite().equals(type)) {
                assert type != null;
                Ouvrier nouveau = createOuvrierFromFields(type, nom, matricule, salaire, duree, spec);
                ouvriers.set(row, nouveau);
            } else {
                // même spécialité : on modifie l'objet existant
                original.setNom(nom);
                original.setMatricule(matricule);
                original.setSalaire(salaire);
                original.setDureeContrat(duree);
                original.setAttributSpecifique(spec);
            }

            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Matricule, salaire et durée doivent être des nombres valides.");
        } catch (Exception ex) {
            showError("Erreur lors de la modification : " + ex.getMessage());
        }
    }

    private void supprimerOuvrier() {
        int row = table.getSelectedRow();
        if (row == -1) { showError("Sélectionne d'abord l'ouvrier à supprimer."); return; }
        int confirm = JOptionPane.showConfirmDialog(frame, "Confirmer suppression ?", "Supprimer", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            ouvriers.remove(row);
            refreshTable();
        }
    }

    private Ouvrier createOuvrierFromFields(String type, String nom, int matricule, double salaire, int duree, String spec) {
        switch(type) {
            case "Macon":
                double taux;
                try { taux = Double.parseDouble(spec); } catch (Exception e) { taux = 0; }
                return new Macon(nom, matricule, salaire, duree, taux);
            case "Menuisier":
                return new Menuisier(nom, matricule, salaire, duree, spec);
            case "Electricien":
                return new Electricien(nom, matricule, salaire, duree, spec);
            case "Plombier":
                return new Plombier(nom, matricule, salaire, duree, spec);
            default:
                return new Macon(nom, matricule, salaire, duree, 0);
        }
    }

    private void rechercher() {
        String texte = tfRecherche.getText().trim().toLowerCase();
        if (texte.isEmpty()) { refreshTable(); return; }

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Ouvrier o : ouvriers) {
            if (String.valueOf(o.getMatricule()).contains(texte) || o.getNom().toLowerCase().contains(texte)) {
                model.addRow(new Object[] {
                    o.getMatricule(), o.getNom(), o.getSpecialite(), o.getSalaire(), o.getDureeContrat(), o.getAttributSpecifique()
                });
            }
        }
    }

    private void remplirFormDepuisSelection() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        Ouvrier o = ouvriers.get(row);
        tfNom.setText(o.getNom());
        tfMatricule.setText(String.valueOf(o.getMatricule()));
        tfSalaire.setText(String.valueOf(o.getSalaire()));
        tfDureeContrat.setText(String.valueOf(o.getDureeContrat()));
        cbType.setSelectedItem(o.getSpecialite());
        tfSpecifique.setText(o.getAttributSpecifique());
    }

    private void clearForm() {
        tfNom.setText("");
        tfMatricule.setText("");
        tfSalaire.setText("");
        tfDureeContrat.setText("");
        tfSpecifique.setText("");
        cbType.setSelectedIndex(0);
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Ouvrier o : ouvriers) {
            model.addRow(new Object[] {
                o.getMatricule(), o.getNom(), o.getSpecialite(), o.getSalaire(), o.getDureeContrat(), o.getAttributSpecifique()
            });
        }
    }

    /* =========================
       PERSISTENCE (fichier)
       ========================= */

    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STORAGE_FILE))) {
            oos.writeObject(ouvriers);
            JOptionPane.showMessageDialog(frame, "Sauvegarde réussie dans " + STORAGE_FILE);
        } catch (IOException e) {
            showError("Erreur sauvegarde : " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        File f = new File(STORAGE_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof java.util.List) {
                ouvriers = (java.util.List<Ouvrier>) obj;
            }
        } catch (Exception e) {
            showError("Erreur chargement : " + e.getMessage());
            ouvriers = new ArrayList<>();
        }
    }

    /* ===========================
       UTILITAIRES
       =========================== */

    private void showError(String msg) {
        JOptionPane.showMessageDialog(frame, msg, "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    /* ====================
       MAIN
       ==================== */

    static void main() {
        // Pour look and feel natif (optionnel)
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}

        SwingUtilities.invokeLater(GestionOuvriers::new);
    }
}
