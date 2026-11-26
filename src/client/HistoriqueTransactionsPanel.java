package client;

import model.Compte;
import model.Transaction;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Vue Swing de l'Historique complet des mouvements financiers TrustPay.
 * Comporte un filtre déroulant par type d'opération (Dépôts, Retraits, Virements BaridiMob).
 */
public class HistoriqueTransactionsPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JComboBox<String> cbFiltre;
    private final JLabel lblNbOperations;
    private final JLabel lblSoldeActuel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public HistoriqueTransactionsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // En-tête avec Filtre et Titre
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JPanel pnlTitres = new JPanel();
        pnlTitres.setLayout(new BoxLayout(pnlTitres, BoxLayout.Y_AXIS));
        pnlTitres.setOpaque(false);

        JLabel lblTitre = new JLabel("Historique des Transactions");
        lblTitre.setFont(UIUtils.FONT_TITLE);
        lblTitre.setForeground(UIUtils.COLOR_NAVY_DARK);

        JLabel lblSousTitre = new JLabel("Relevé détaillé et filtrage des opérations de votre compte BaridiMob");
        lblSousTitre.setFont(UIUtils.FONT_REGULAR);
        lblSousTitre.setForeground(UIUtils.COLOR_TEXT_MUTED);

        pnlTitres.add(lblTitre);
        pnlTitres.add(Box.createVerticalStrut(4));
        pnlTitres.add(lblSousTitre);

        // Barre d'outils avec Filtre
        JPanel pnlFiltreBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlFiltreBar.setOpaque(false);

        JLabel lblFiltreLib = new JLabel("Filtrer par type :");
        lblFiltreLib.setFont(UIUtils.FONT_BOLD);
        lblFiltreLib.setForeground(UIUtils.COLOR_TEXT_DARK);

        String[] optionsFiltre = {
                "Toutes les opérations",
                "Dépôts (Versements)",
                "Retraits (Débits)",
                "Virements émis (Sortants)",
                "Virements reçus (Entrants)"
        };
        cbFiltre = new JComboBox<>(optionsFiltre);
        cbFiltre.setFont(UIUtils.FONT_REGULAR);
        cbFiltre.setBackground(UIUtils.COLOR_WHITE);
        cbFiltre.setPreferredSize(new Dimension(200, 34));
        cbFiltre.addActionListener(e -> rafraichir());

        JButton btnActualiser = UIUtils.creerBouton("Filtrer", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnActualiser.setFont(UIUtils.FONT_SMALL);
        btnActualiser.addActionListener(e -> rafraichir());

        pnlFiltreBar.add(lblFiltreLib);
        pnlFiltreBar.add(cbFiltre);
        pnlFiltreBar.add(btnActualiser);

        pnlTop.add(pnlTitres, BorderLayout.WEST);
        pnlTop.add(pnlFiltreBar, BorderLayout.EAST);

        // Carte centrale contenant le JTable
        JPanel cardTable = UIUtils.creerCardPanel();
        cardTable.setLayout(new BorderLayout(10, 10));

        JPanel pnlTableTop = new JPanel(new BorderLayout());
        pnlTableTop.setOpaque(false);

        lblNbOperations = new JLabel("0 opération(s)");
        lblNbOperations.setFont(UIUtils.FONT_REGULAR);
        lblNbOperations.setForeground(UIUtils.COLOR_TEXT_MUTED);

        lblSoldeActuel = new JLabel("Solde : 0.00 DZD");
        lblSoldeActuel.setFont(UIUtils.FONT_BOLD);
        lblSoldeActuel.setForeground(UIUtils.COLOR_PRIMARY);

        pnlTableTop.add(lblNbOperations, BorderLayout.WEST);
        pnlTableTop.add(lblSoldeActuel, BorderLayout.EAST);

        String[] colonnes = {
                "Réf", 
                "Date & Heure", 
                "Type d'Opération", 
                "Montant (DZD)", 
                "Solde Après (DZD)", 
                "Description / RIP Concerné"
        };
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UIUtils.styliserTableau(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        cardTable.add(pnlTableTop, BorderLayout.NORTH);
        cardTable.add(scrollPane, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(cardTable, BorderLayout.CENTER);

        rafraichir();
    }

    private String getCodeFiltre() {
        int index = cbFiltre.getSelectedIndex();
        switch (index) {
            case 1: return "DEPOT";
            case 2: return "RETRAIT";
            case 3: return "VIREMENT_ENVOYE";
            case 4: return "VIREMENT_RECU";
            default: return "TOUS";
        }
    }

    public void rafraichir() {
        Compte compte = BanqueClientApp.getCompteClient();
        if (compte != null) {
            lblSoldeActuel.setText("Solde actuel disponible : " + String.format("%,.2f DZD", compte.getSolde()));
        }

        tableModel.setRowCount(0);
        BanqueRemote service = BanqueClientApp.getServiceBancaire();

        if (service != null && compte != null) {
            try {
                String codeFiltre = getCodeFiltre();
                List<Transaction> liste = service.getHistoriqueTransactionsFiltre(compte.getIdCompte(), codeFiltre);

                for (Transaction t : liste) {
                    String typeAffiche = t.getTypeOperation();
                    if ("VIREMENT_ENVOYE".equals(typeAffiche)) typeAffiche = "Virement Émis (RIP)";
                    else if ("VIREMENT_RECU".equals(typeAffiche)) typeAffiche = "Virement Reçu (RIP)";
                    else if ("DEPOT".equals(typeAffiche)) typeAffiche = "Dépôt (Versement)";
                    else if ("RETRAIT".equals(typeAffiche)) typeAffiche = "Retrait (GAB)";

                    String signe = (t.getTypeOperation().equals("DEPOT") || t.getTypeOperation().equals("VIREMENT_RECU")) ? "+" : "-";

                    tableModel.addRow(new Object[]{
                            "#" + t.getIdTransaction(),
                            t.getDateTransaction() != null ? dateFormat.format(t.getDateTransaction()) : "---",
                            typeAffiche,
                            signe + String.format("%,.2f", t.getMontant()),
                            String.format("%,.2f", t.getSoldeApres()),
                            t.getDescription()
                    });
                }

                lblNbOperations.setText(liste.size() + " opération(s) enregistrée(s)");

            } catch (Exception e) {
                System.err.println("Erreur chargement historique : " + e.getMessage());
            }
        }
    }
}
