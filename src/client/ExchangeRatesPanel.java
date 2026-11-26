package client;

import model.TauxChange;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Vue Swing des Taux de Change & Convertisseur.
 * Barème Enseignante (1 pt) :
 * - Affichage des taux de change EUR/DZD et USD/DZD
 * - Convertisseur interactif temps réel
 */
public class ExchangeRatesPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JTextField tfMontantSource;
    private final JComboBox<String> cbSource;
    private final JComboBox<String> cbCible;
    private final JLabel lblResultatConversion;

    public ExchangeRatesPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel pnlContenu = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlContenu.setBackground(UIUtils.COLOR_BG_LIGHT);

        // --- CARTE GAUCHE : Tableau des Taux Officiels ---
        JPanel cardTaux = UIUtils.creerCardPanel();
        cardTaux.setLayout(new BorderLayout(15, 15));

        JLabel lblTitreTaux = new JLabel("Grille des Taux de Change");
        lblTitreTaux.setFont(UIUtils.FONT_TITLE);
        lblTitreTaux.setForeground(UIUtils.COLOR_NAVY_DARK);

        String[] cols = {"Paire", "Devise Source", "Devise Cible", "Valeur du Taux"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UIUtils.styliserTableau(table);
        JScrollPane scrollTable = new JScrollPane(table);
        scrollTable.setBorder(BorderFactory.createEmptyBorder());

        cardTaux.add(lblTitreTaux, BorderLayout.NORTH);
        cardTaux.add(scrollTable, BorderLayout.CENTER);

        // --- CARTE DROITE : Simulateur / Convertisseur interactif ---
        JPanel cardConvert = UIUtils.creerCardPanel();
        cardConvert.setLayout(new BoxLayout(cardConvert, BoxLayout.Y_AXIS));

        JLabel lblTitreConvert = new JLabel("Convertisseur de Devises");
        lblTitreConvert.setFont(UIUtils.FONT_TITLE);
        lblTitreConvert.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreConvert.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSousTitreConvert = new JLabel("Calcul instantané selon les cours enregistrés");
        lblSousTitreConvert.setFont(UIUtils.FONT_REGULAR);
        lblSousTitreConvert.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSousTitreConvert.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfMontantSource = UIUtils.creerTextField(10);
        tfMontantSource.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tfMontantSource.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfMontantSource.setText("100.00");

        String[] devises = {"EUR", "USD", "DZD"};
        cbSource = new JComboBox<>(devises);
        cbSource.setFont(UIUtils.FONT_BOLD);
        cbSource.setBackground(UIUtils.COLOR_WHITE);
        cbSource.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbSource.setAlignmentX(Component.LEFT_ALIGNMENT);

        cbCible = new JComboBox<>(devises);
        cbCible.setFont(UIUtils.FONT_BOLD);
        cbCible.setBackground(UIUtils.COLOR_WHITE);
        cbCible.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cbCible.setSelectedItem("DZD");
        cbCible.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnConvertir = UIUtils.creerBouton("Calculer la conversion", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnConvertir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnConvertir.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnConvertir.addActionListener(e -> calculerConversion());

        // Résultat visuel
        JPanel pnlResultat = new JPanel(new BorderLayout());
        pnlResultat.setBackground(new Color(240, 249, 255));
        pnlResultat.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_PRIMARY, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        pnlResultat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        pnlResultat.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblResultatConversion = new JLabel("Résultat : ---", SwingConstants.CENTER);
        lblResultatConversion.setFont(UIUtils.FONT_SUBTITLE);
        lblResultatConversion.setForeground(UIUtils.COLOR_NAVY_DARK);
        pnlResultat.add(lblResultatConversion, BorderLayout.CENTER);

        // Assemblage Convertisseur
        cardConvert.add(lblTitreConvert);
        cardConvert.add(Box.createVerticalStrut(4));
        cardConvert.add(lblSousTitreConvert);
        cardConvert.add(Box.createVerticalStrut(20));

        cardConvert.add(creerLabelForm("Montant à convertir :"));
        cardConvert.add(Box.createVerticalStrut(4));
        cardConvert.add(tfMontantSource);
        cardConvert.add(Box.createVerticalStrut(12));

        cardConvert.add(creerLabelForm("De la devise :"));
        cardConvert.add(Box.createVerticalStrut(4));
        cardConvert.add(cbSource);
        cardConvert.add(Box.createVerticalStrut(12));

        cardConvert.add(creerLabelForm("Vers la devise :"));
        cardConvert.add(Box.createVerticalStrut(4));
        cardConvert.add(cbCible);
        cardConvert.add(Box.createVerticalStrut(18));

        cardConvert.add(btnConvertir);
        cardConvert.add(Box.createVerticalStrut(20));
        cardConvert.add(pnlResultat);
        cardConvert.add(Box.createVerticalGlue());

        pnlContenu.add(cardTaux);
        pnlContenu.add(cardConvert);

        add(pnlContenu, BorderLayout.CENTER);

        rafraichir();
    }

    private JLabel creerLabelForm(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(UIUtils.FONT_BOLD);
        l.setForeground(UIUtils.COLOR_TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void calculerConversion() {
        String montantStr = tfMontantSource.getText().trim().replace(',', '.');
        String src = (String) cbSource.getSelectedItem();
        String dst = (String) cbCible.getSelectedItem();

        if (montantStr.isEmpty() || src == null || dst == null) {
            return;
        }

        try {
            double montant = Double.parseDouble(montantStr);
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant doit être supérieur à zéro.", "Montant Invalide", JOptionPane.WARNING_MESSAGE);
                return;
            }
            BanqueRemote service = BanqueClientApp.getServiceBancaire();
            if (service != null) {
                double converti = service.convertirDevise(montant, src, dst);
                lblResultatConversion.setText(String.format("%,.2f %s = %,.2f %s", montant, src, converti, dst));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer une valeur numérique valide.", "Format Invalide", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du calcul : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichir() {
        tableModel.setRowCount(0);
        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        if (service != null) {
            try {
                List<TauxChange> liste = service.getTousLesTauxChange();
                for (TauxChange tc : liste) {
                    tableModel.addRow(new Object[]{
                            tc.getDeviseSource() + " / " + tc.getDeviseCible(),
                            tc.getDeviseSource(),
                            tc.getDeviseCible(),
                            String.format("%.4f", tc.getTaux())
                    });
                }
            } catch (Exception e) {
                System.err.println("Erreur chargement taux : " + e.getMessage());
            }
        }
        calculerConversion();
    }
}
