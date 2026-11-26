package client;

import model.Client;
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
 * Vue Dashboard principale TrustPay.
 * Affiche la carte VIP BaridiMob avec le RIP 20 chiffres, les cartes de solde,
 * les raccourcis d'opérations et le tableau des dernières transactions.
 */
public class DashboardPanel extends JPanel {

    private final MainDashboardView parentView;
    private final JLabel lblSolde;
    private final JLabel lblCapaciteCredit;
    private final JPanel pnlRipHolder;
    private final DefaultTableModel tableModel;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public DashboardPanel(MainDashboardView parentView) {
        this.parentView = parentView;

        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(18, 25, 20, 25));

        // 1. En-tête de bienvenue
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        Client c = BanqueClientApp.getClientConnecte();
        String prenom = c != null ? c.getPrenom() : "Client";
        JLabel lblWelcome = new JLabel("Bienvenue, " + prenom + " !");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblWelcome.setForeground(UIUtils.COLOR_NAVY_DARK);

        JLabel lblTag = new JLabel("TrustPay Algérie • Paiements, Virements RIP & Gestion de Crédit");
        lblTag.setFont(UIUtils.FONT_REGULAR);
        lblTag.setForeground(UIUtils.COLOR_TEXT_MUTED);

        pnlHeader.add(lblWelcome, BorderLayout.NORTH);
        pnlHeader.add(lblTag, BorderLayout.SOUTH);

        // 2. Grille Supérieure : Carte VIP BaridiMob + Cartes Solde & Capacité d'emprunt
        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 15, 0));
        pnlCards.setOpaque(false);
        pnlCards.setPreferredSize(new Dimension(0, 115));

        Compte compte = BanqueClientApp.getCompteClient();
        double solde = compte != null ? compte.getSolde() : 0.0;
        double salaire = c != null ? c.getSalaire() : 0.0;
        double capaciteMensuelle = salaire * 0.30;

        // Carte 1 : Carte VIP BaridiMob RIP
        pnlRipHolder = new JPanel(new BorderLayout());
        pnlRipHolder.setOpaque(false);
        String ripActuel = compte != null ? compte.getNumeroCompte() : "00799999000000000000";
        String nomTitulaire = c != null ? c.getNomComplet() : "Client";
        pnlRipHolder.add(UIUtils.creerRipCard(ripActuel, nomTitulaire));

        // Carte 2 : Solde disponible
        JPanel cardSolde = UIUtils.creerStatCard(
                "Solde Disponible",
                String.format("%,.2f DZD", solde),
                "Compte Courant Particulier",
                UIUtils.COLOR_PRIMARY
        );
        lblSolde = (JLabel) ((JPanel) cardSolde.getComponent(0)).getComponent(2);

        // Carte 3 : Capacité mensuelle crédit (30% du salaire)
        JPanel cardCredit = UIUtils.creerStatCard(
                "Capacité de Crédit (Max 30%)",
                String.format("%,.2f DZD/m", capaciteMensuelle),
                "Plafond d'endettement mensuel",
                new Color(139, 92, 246)
        );
        lblCapaciteCredit = (JLabel) ((JPanel) cardCredit.getComponent(0)).getComponent(2);

        pnlCards.add(pnlRipHolder);
        pnlCards.add(cardSolde);
        pnlCards.add(cardCredit);

        // 3. Barre d'accès rapide
        JPanel pnlActions = UIUtils.creerCardPanel();
        pnlActions.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        JLabel lblActionsTitre = new JLabel("Accès Rapide : ");
        lblActionsTitre.setFont(UIUtils.FONT_BOLD);
        lblActionsTitre.setForeground(UIUtils.COLOR_TEXT_DARK);

        JButton btnVirement = UIUtils.creerBouton("Envoyer Virement RIP", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnVirement.addActionListener(e -> parentView.naviguerVers(4));

        JButton btnDepot = UIUtils.creerBouton("+ Dépôt", UIUtils.COLOR_SUCCESS, UIUtils.COLOR_WHITE);
        btnDepot.addActionListener(e -> parentView.naviguerVers(2));

        JButton btnRetrait = UIUtils.creerBouton("- Retrait", UIUtils.COLOR_DANGER, UIUtils.COLOR_WHITE);
        btnRetrait.addActionListener(e -> parentView.naviguerVers(3));

        JButton btnCredit = UIUtils.creerBouton("Simuler Crédit", UIUtils.COLOR_NAVY_DARK, UIUtils.COLOR_WHITE);
        btnCredit.addActionListener(e -> parentView.naviguerVers(8));

        JButton btnNouveauCompte = UIUtils.creerBouton("+ Nouveau Compte", new Color(14, 165, 233), UIUtils.COLOR_WHITE);
        btnNouveauCompte.addActionListener(e -> {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Souhaitez-vous ouvrir le formulaire d'inscription pour créer un nouveau compte ?",
                    "Création d'un Nouveau Compte",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);
            if (reponse == JOptionPane.YES_OPTION) {
                BanqueClientApp.afficherVueInscription();
            }
        });

        pnlActions.add(lblActionsTitre);
        pnlActions.add(btnVirement);
        pnlActions.add(btnDepot);
        pnlActions.add(btnRetrait);
        pnlActions.add(btnCredit);
        pnlActions.add(btnNouveauCompte);

        // 4. Dernières opérations
        JPanel pnlRecent = UIUtils.creerCardPanel();
        pnlRecent.setLayout(new BorderLayout(10, 10));

        JLabel lblRecentTitre = new JLabel("Dernières opérations récentes");
        lblRecentTitre.setFont(UIUtils.FONT_SUBTITLE);
        lblRecentTitre.setForeground(UIUtils.COLOR_NAVY_DARK);

        String[] colonnes = {"Date & Heure", "Type", "Montant (DZD)", "Solde Après (DZD)", "Description / Tiers"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        UIUtils.styliserTableau(table);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        pnlRecent.add(lblRecentTitre, BorderLayout.NORTH);
        pnlRecent.add(scrollPane, BorderLayout.CENTER);

        // Assemblage
        JPanel pnlTop = new JPanel();
        pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));
        pnlTop.setOpaque(false);

        pnlTop.add(pnlHeader);
        pnlTop.add(Box.createVerticalStrut(14));
        pnlTop.add(pnlCards);
        pnlTop.add(Box.createVerticalStrut(14));
        pnlTop.add(pnlActions);
        pnlTop.add(Box.createVerticalStrut(14));

        add(pnlTop, BorderLayout.NORTH);
        add(pnlRecent, BorderLayout.CENTER);

        rafraichir();
    }

    public void rafraichir() {
        Compte compte = BanqueClientApp.getCompteClient();
        Client client = BanqueClientApp.getClientConnecte();

        if (compte != null) {
            lblSolde.setText(String.format("%,.2f DZD", compte.getSolde()));
            pnlRipHolder.removeAll();
            pnlRipHolder.add(UIUtils.creerRipCard(compte.getNumeroCompte(), client != null ? client.getNomComplet() : "Client"));
            pnlRipHolder.revalidate();
            pnlRipHolder.repaint();
        }

        if (client != null) {
            double cap = client.getSalaire() * 0.30;
            lblCapaciteCredit.setText(String.format("%,.2f DZD/m", cap));
        }

        tableModel.setRowCount(0);
        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        if (service != null && compte != null) {
            try {
                List<Transaction> list = service.getHistoriqueTransactions(compte.getIdCompte());
                int count = 0;
                for (Transaction t : list) {
                    if (count++ >= 7) break;
                    String type = t.getTypeOperation();
                    if ("VIREMENT_ENVOYE".equals(type)) type = "Virement Émis";
                    else if ("VIREMENT_RECU".equals(type)) type = "Virement Reçu";

                    String signe = (t.getTypeOperation().equals("DEPOT") || t.getTypeOperation().equals("VIREMENT_RECU")) ? "+" : "-";

                    tableModel.addRow(new Object[]{
                            t.getDateTransaction() != null ? dateFormat.format(t.getDateTransaction()) : "---",
                            type,
                            signe + String.format("%,.2f", t.getMontant()),
                            String.format("%,.2f", t.getSoldeApres()),
                            t.getDescription()
                    });
                }
            } catch (Exception e) {
                System.err.println("Erreur chargement transactions dashboard : " + e.getMessage());
            }
        }
    }
}
