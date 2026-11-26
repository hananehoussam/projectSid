package client;

import model.Compte;
import model.Virement;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Vue Swing dédiée à la Réception des virements (BaridiMob RIP).
 * Affiche clairement les virements reçus avec le RIP de l'expéditeur et son nom.
 */
public class ReceptionVirementsPanel extends JPanel {

    private final DefaultTableModel tableModel;
    private final JLabel lblTotalRecu;
    private final JLabel lblSoldeActuel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public ReceptionVirementsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // En-tête
        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setOpaque(false);

        JPanel pnlTitres = new JPanel();
        pnlTitres.setLayout(new BoxLayout(pnlTitres, BoxLayout.Y_AXIS));
        pnlTitres.setOpaque(false);

        JLabel lblTitre = new JLabel("Virements Reçus (Paiements par RIP)");
        lblTitre.setFont(UIUtils.FONT_TITLE);
        lblTitre.setForeground(UIUtils.COLOR_NAVY_DARK);

        JLabel lblSousTitre = new JLabel("Fonds reçus sur votre compte BaridiMob avec identité et RIP de l'expéditeur");
        lblSousTitre.setFont(UIUtils.FONT_REGULAR);
        lblSousTitre.setForeground(UIUtils.COLOR_TEXT_MUTED);

        pnlTitres.add(lblTitre);
        pnlTitres.add(Box.createVerticalStrut(4));
        pnlTitres.add(lblSousTitre);

        JPanel pnlStats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlStats.setOpaque(false);

        lblTotalRecu = new JLabel("Total reçu : 0.00 DZD");
        lblTotalRecu.setFont(UIUtils.FONT_BOLD);
        lblTotalRecu.setForeground(UIUtils.COLOR_SUCCESS);

        lblSoldeActuel = new JLabel("Solde : 0.00 DZD");
        lblSoldeActuel.setFont(UIUtils.FONT_BOLD);
        lblSoldeActuel.setForeground(UIUtils.COLOR_PRIMARY);

        pnlStats.add(lblTotalRecu);
        pnlStats.add(lblSoldeActuel);

        pnlTop.add(pnlTitres, BorderLayout.WEST);
        pnlTop.add(pnlStats, BorderLayout.EAST);

        // Tableau
        JPanel cardTable = UIUtils.creerCardPanel();
        cardTable.setLayout(new BorderLayout(10, 10));

        String[] cols = {"Réf Virement", "Date & Heure", "Nom Expéditeur", "RIP Expéditeur BaridiMob", "Montant Reçu (DZD)", "Motif", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UIUtils.styliserTableau(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        cardTable.add(scroll, BorderLayout.CENTER);

        add(pnlTop, BorderLayout.NORTH);
        add(cardTable, BorderLayout.CENTER);

        rafraichir();
    }

    public void rafraichir() {
        Compte compte = BanqueClientApp.getCompteClient();
        if (compte != null) {
            lblSoldeActuel.setText("Solde actuel : " + String.format("%,.2f DZD", compte.getSolde()));
        }

        tableModel.setRowCount(0);
        double totalRecu = 0.0;

        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        if (service != null && compte != null) {
            try {
                List<Virement> liste = service.getVirementsRecus(compte.getIdCompte());
                for (Virement v : liste) {
                    totalRecu += v.getMontant();
                    tableModel.addRow(new Object[]{
                            "VIR-" + v.getIdVirement(),
                            v.getDateVirement() != null ? dateFormat.format(v.getDateVirement()) : "---",
                            v.getNomExpediteur() != null ? v.getNomExpediteur() : "Utilisateur TrustPay",
                            UIUtils.formaterRip(v.getNumeroCompteExpediteur()),
                            String.format("+%,.2f", v.getMontant()),
                            v.getMotif() != null && !v.getMotif().isEmpty() ? v.getMotif() : "Virement standard",
                            v.getStatut()
                    });
                }
                lblTotalRecu.setText("Total reçu : " + String.format("%,.2f DZD", totalRecu));
            } catch (Exception e) {
                System.err.println("Erreur chargement virements reçus : " + e.getMessage());
            }
        }
    }
}
