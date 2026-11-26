package client;

import model.Client;
import model.Credit;
import model.EcheanceAmortissement;
import rmi.BanqueRemote;
import rmi.ResultatCredit;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Vue Swing de Demande de Crédit Bancaire et Tableau d'Amortissement.
 * Page N° 9 du menu latéral.
 * - Formulaire : Âge, Salaire, Montant du crédit demandé.
 * - Règle stricte : Mensualité <= 30% du salaire mensuel.
 * - Affichage de la décision (Accordé / Refusé avec motif).
 * - Affichage du tableau d'amortissement complet (Échéances, mensualités, capital, intérêts, solde restant).
 */
public class CreditPanel extends JPanel {

    private final JTextField tfAge;
    private final JTextField tfSalaire;
    private final JTextField tfMontantCredit;

    // Panneau de décision
    private final JLabel lblStatutBadge;
    private final JLabel lblDetailDuree;
    private final JLabel lblDetailMensualite;
    private final JLabel lblDetailRatio;
    private final JLabel lblDetailTotal;
    private final JTextArea taMotif;

    // Tableaux
    private final DefaultTableModel modelAmortissement;
    private final DefaultTableModel modelHistorique;
    private final JTabbedPane tabbedPane;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

    public CreditPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        // 1. Haut : Formulaire de demande à gauche + Résultat à droite
        JPanel pnlHaut = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlHaut.setBackground(UIUtils.COLOR_BG_LIGHT);
        pnlHaut.setPreferredSize(new Dimension(0, 360));

        // --- FORMULAIRE ---
        JPanel cardForm = UIUtils.creerCardPanel();
        cardForm.setLayout(new BoxLayout(cardForm, BoxLayout.Y_AXIS));

        JPanel pnlFormHeader = new JPanel(new BorderLayout());
        pnlFormHeader.setOpaque(false);

        JLabel lblTitreForm = new JLabel("Demande de Crédit Bancaire");
        lblTitreForm.setFont(UIUtils.FONT_TITLE);
        lblTitreForm.setForeground(UIUtils.COLOR_NAVY_DARK);

        JLabel lblBadgeAuto = new JLabel("✓ Profil auto-chargé");
        lblBadgeAuto.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadgeAuto.setOpaque(true);
        lblBadgeAuto.setBackground(new Color(220, 252, 231));
        lblBadgeAuto.setForeground(UIUtils.COLOR_SUCCESS);
        lblBadgeAuto.setBorder(new EmptyBorder(3, 8, 3, 8));

        pnlFormHeader.add(lblTitreForm, BorderLayout.WEST);
        pnlFormHeader.add(lblBadgeAuto, BorderLayout.EAST);

        JLabel lblRegleInfo = new JLabel("Âge et salaire récupérés automatiquement • Mensualité max <= 30% du salaire");
        lblRegleInfo.setFont(UIUtils.FONT_SMALL);
        lblRegleInfo.setForeground(UIUtils.COLOR_PRIMARY);
        lblRegleInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfAge = UIUtils.creerTextField(5);
        tfSalaire = UIUtils.creerTextField(10);
        tfMontantCredit = UIUtils.creerTextField(10);
        tfMontantCredit.setText("200000.00");

        // Boutons de scénarios de test pour la soutenance (Accord / Refus Âge / Refus Salaire / Refus Ratio)
        JPanel pnlScenarios = new JPanel(new GridLayout(1, 4, 6, 0));
        pnlScenarios.setOpaque(false);
        pnlScenarios.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JButton btnCasValide = UIUtils.creerBouton("Mon Profil (Auto)", new Color(220, 252, 231), UIUtils.COLOR_SUCCESS);
        btnCasValide.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCasValide.addActionListener(e -> {
            Client c = BanqueClientApp.getClientConnecte();
            if (c != null) {
                tfAge.setText(String.valueOf(c.getAge()));
                tfSalaire.setText(String.format(java.util.Locale.US, "%.2f", c.getSalaire()));
            } else {
                tfAge.setText("22");
                tfSalaire.setText("75000.00");
            }
            tfMontantCredit.setText("200000.00");
        });

        JButton btnCasAgeRefus = UIUtils.creerBouton("Refus Âge (80 ans)", new Color(254, 226, 226), UIUtils.COLOR_DANGER);
        btnCasAgeRefus.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCasAgeRefus.addActionListener(e -> {
            tfAge.setText("80");
            tfSalaire.setText("75000.00");
            tfMontantCredit.setText("200000.00");
        });

        JButton btnCasSalaireRefus = UIUtils.creerBouton("Refus Salaire (<30k)", new Color(254, 226, 226), UIUtils.COLOR_DANGER);
        btnCasSalaireRefus.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCasSalaireRefus.addActionListener(e -> {
            tfAge.setText("35");
            tfSalaire.setText("20000.00");
            tfMontantCredit.setText("100000.00");
        });

        JButton btnCasRatioRefus = UIUtils.creerBouton("Refus Endettement", new Color(254, 226, 226), UIUtils.COLOR_DANGER);
        btnCasRatioRefus.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btnCasRatioRefus.addActionListener(e -> {
            tfAge.setText("25");
            tfSalaire.setText("45000.00");
            tfMontantCredit.setText("2000000.00");
        });

        pnlScenarios.add(btnCasValide);
        pnlScenarios.add(btnCasAgeRefus);
        pnlScenarios.add(btnCasSalaireRefus);
        pnlScenarios.add(btnCasRatioRefus);

        JButton btnEvaluer = UIUtils.creerBouton("Évaluer & Simuler la Demande", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnEvaluer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnEvaluer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEvaluer.addActionListener(e -> evaluerDemandeCredit());

        cardForm.add(pnlFormHeader);
        cardForm.add(Box.createVerticalStrut(3));
        cardForm.add(lblRegleInfo);
        cardForm.add(Box.createVerticalStrut(12));

        cardForm.add(creerLigneForm("Âge du titulaire (ans) :", tfAge));
        cardForm.add(Box.createVerticalStrut(6));
        cardForm.add(creerLigneForm("Salaire mensuel (DZD) :", tfSalaire));
        cardForm.add(Box.createVerticalStrut(6));
        cardForm.add(creerLigneForm("Montant du crédit souhaité :", tfMontantCredit));
        cardForm.add(Box.createVerticalStrut(10));
        cardForm.add(pnlScenarios);
        cardForm.add(Box.createVerticalStrut(10));
        cardForm.add(btnEvaluer);

        // --- DÉCISION & CONDITIONS ---
        JPanel pnlResultat = UIUtils.creerCardPanel();
        pnlResultat.setLayout(new BoxLayout(pnlResultat, BoxLayout.Y_AXIS));

        JLabel lblTitreRes = new JLabel("Décision & Modalités");
        lblTitreRes.setFont(UIUtils.FONT_TITLE);
        lblTitreRes.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreRes.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblStatutBadge = new JLabel("EN ATTENTE D'ÉVALUATION", SwingConstants.CENTER);
        lblStatutBadge.setFont(UIUtils.FONT_BOLD);
        lblStatutBadge.setOpaque(true);
        lblStatutBadge.setBackground(UIUtils.COLOR_BG_LIGHT);
        lblStatutBadge.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblStatutBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblStatutBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStatutBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        lblDetailDuree = creerLabelDetail("Nombre d'échéances : -");
        lblDetailMensualite = creerLabelDetail("Montant de l'échéance : -");
        lblDetailRatio = creerLabelDetail("Taux d'endettement sur salaire : -");
        lblDetailTotal = creerLabelDetail("Montant total à rembourser : -");

        taMotif = new JTextArea("Saisissez vos paramètres et cliquez sur 'Évaluer' pour analyser l'éligibilité.");
        taMotif.setFont(UIUtils.FONT_REGULAR);
        taMotif.setLineWrap(true);
        taMotif.setWrapStyleWord(true);
        taMotif.setEditable(false);
        taMotif.setBackground(new Color(248, 250, 252));
        taMotif.setBorder(new EmptyBorder(8, 8, 8, 8));
        taMotif.setAlignmentX(Component.LEFT_ALIGNMENT);
        taMotif.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        pnlResultat.add(lblTitreRes);
        pnlResultat.add(Box.createVerticalStrut(8));
        pnlResultat.add(lblStatutBadge);
        pnlResultat.add(Box.createVerticalStrut(10));
        pnlResultat.add(lblDetailDuree);
        pnlResultat.add(Box.createVerticalStrut(5));
        pnlResultat.add(lblDetailMensualite);
        pnlResultat.add(Box.createVerticalStrut(5));
        pnlResultat.add(lblDetailRatio);
        pnlResultat.add(Box.createVerticalStrut(5));
        pnlResultat.add(lblDetailTotal);
        pnlResultat.add(Box.createVerticalStrut(8));
        pnlResultat.add(taMotif);

        pnlHaut.add(cardForm);
        pnlHaut.add(pnlResultat);

        // 2. Bas : Onglets (Tableau d'amortissement & Historique des dossiers)
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIUtils.FONT_BOLD);

        // Onglet 1 : Tableau d'Amortissement
        JPanel pnlAmort = new JPanel(new BorderLayout());
        pnlAmort.setBackground(UIUtils.COLOR_WHITE);

        String[] colsAmort = {"Mois N°", "Mensualité (DZD)", "Part Capital (DZD)", "Part Intérêt (DZD)", "Capital Restant Dû (DZD)"};
        modelAmortissement = new DefaultTableModel(colsAmort, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableAmort = new JTable(modelAmortissement);
        UIUtils.styliserTableau(tableAmort);
        JScrollPane scrollAmort = new JScrollPane(tableAmort);
        scrollAmort.setBorder(BorderFactory.createEmptyBorder());
        pnlAmort.add(scrollAmort, BorderLayout.CENTER);

        // Onglet 2 : Historique des crédits
        JPanel pnlHisto = new JPanel(new BorderLayout());
        pnlHisto.setBackground(UIUtils.COLOR_WHITE);

        String[] colsHisto = {"ID Dossier", "Date", "Montant Demandé (DZD)", "Durée (Mois)", "Mensualité (DZD)", "Statut", "Motif"};
        modelHistorique = new DefaultTableModel(colsHisto, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableHisto = new JTable(modelHistorique);
        UIUtils.styliserTableau(tableHisto);
        JScrollPane scrollHisto = new JScrollPane(tableHisto);
        scrollHisto.setBorder(BorderFactory.createEmptyBorder());
        pnlHisto.add(scrollHisto, BorderLayout.CENTER);

        tabbedPane.addTab("Tableau d'Amortissement des Échéances", pnlAmort);
        tabbedPane.addTab("Historique des Demandes de Crédit", pnlHisto);

        add(pnlHaut, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        rafraichir();
    }

    private JPanel creerLigneForm(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(UIUtils.COLOR_WHITE);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(UIUtils.FONT_BOLD);
        l.setPreferredSize(new Dimension(200, 30));
        l.setForeground(UIUtils.COLOR_TEXT_DARK);

        p.add(l, BorderLayout.WEST);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JLabel creerLabelDetail(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(UIUtils.FONT_REGULAR);
        l.setForeground(UIUtils.COLOR_TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void evaluerDemandeCredit() {
        Client client = BanqueClientApp.getClientConnecte();
        BanqueRemote service = BanqueClientApp.getServiceBancaire();

        if (client == null || service == null) {
            JOptionPane.showMessageDialog(this, "Session client ou service RMI indisponible.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int age = Integer.parseInt(tfAge.getText().trim());
            double salaire = Double.parseDouble(tfSalaire.getText().trim().replace(',', '.'));
            double montant = Double.parseDouble(tfMontantCredit.getText().trim().replace(',', '.'));

            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant demandé doit être supérieur à zéro.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            ResultatCredit res = service.simulerEtDemanderCredit(client.getIdClient(), age, salaire, montant);
            modelAmortissement.setRowCount(0);

            if (res.isAccorde()) {
                lblStatutBadge.setText("DOSSIER ACCORDÉ (FÉLICITATIONS)");
                lblStatutBadge.setBackground(UIUtils.COLOR_SUCCESS);
                lblStatutBadge.setForeground(UIUtils.COLOR_WHITE);

                lblDetailDuree.setText(String.format("Nombre d'échéances : %d mois", res.getDureeMois()));
                lblDetailMensualite.setText(String.format("Montant de chaque échéance : %,.2f DZD / mois", res.getMensualite()));
                lblDetailRatio.setText(String.format("Part du salaire mensuel : %.1f %% (Condition <= 30%% respectée)", res.getRatioEndettement()));
                lblDetailTotal.setText(String.format("Total à rembourser : %,.2f DZD (Taux annuel : %.1f%%)", res.getMontantTotalRembourser(), res.getTauxAnnuel()));
                taMotif.setText(res.getMotif());

                // Remplissage du tableau d'amortissement
                if (res.getAmortissements() != null) {
                    for (EcheanceAmortissement ech : res.getAmortissements()) {
                        modelAmortissement.addRow(new Object[]{
                                "Mois " + ech.getNumeroMois(),
                                String.format("%,.2f", ech.getMensualite()),
                                String.format("%,.2f", ech.getPartCapital()),
                                String.format("%,.2f", ech.getPartInteret()),
                                String.format("%,.2f", ech.getCapitalRestantDu())
                        });
                    }
                }

                tabbedPane.setSelectedIndex(0); // Basculer sur le tableau d'amortissement

                JOptionPane.showMessageDialog(this,
                        "Votre demande de crédit a été ACCORDÉE !\n\n" +
                        "- Montant : " + String.format("%,.2f DZD\n", res.getMontantDemande()) +
                        "- Durée : " + res.getDureeMois() + " mois\n" +
                        "- Mensualité : " + String.format("%,.2f DZD / mois\n", res.getMensualite()) +
                        "- Taux d'endettement : " + String.format("%.1f %%\n", res.getRatioEndettement()) +
                        "Consultez le tableau d'amortissement ci-dessous pour le calendrier des échéances.",
                        "Crédit Accordé",
                        JOptionPane.INFORMATION_MESSAGE);

            } else {
                lblStatutBadge.setText("DEMANDE REFUSÉE");
                lblStatutBadge.setBackground(UIUtils.COLOR_DANGER);
                lblStatutBadge.setForeground(UIUtils.COLOR_WHITE);

                lblDetailDuree.setText("Nombre d'échéances : Non applicable");
                lblDetailMensualite.setText("Montant de l'échéance : Non applicable");
                lblDetailRatio.setText("Ratio sur salaire : Dépasse la limite autorisée de 30%");
                lblDetailTotal.setText("Total à rembourser : Non applicable");
                taMotif.setText(res.getMotif());

                JOptionPane.showMessageDialog(this,
                        "Votre demande de crédit a été REFUSÉE.\n\n" +
                        "Motif explicite du refus :\n" + res.getMotif(),
                        "Demande Refusée",
                        JOptionPane.WARNING_MESSAGE);
            }

            rafraichirHistorique();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner des valeurs numériques valides.", "Format Invalide", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur lors du traitement : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rafraichirHistorique() {
        Client client = BanqueClientApp.getClientConnecte();
        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        modelHistorique.setRowCount(0);

        if (service != null && client != null) {
            try {
                List<Credit> liste = service.getHistoriqueCredits(client.getIdClient());
                for (Credit c : liste) {
                    modelHistorique.addRow(new Object[]{
                            "#" + c.getIdCredit(),
                            c.getDateDemande() != null ? dateFormat.format(c.getDateDemande()) : "---",
                            String.format("%,.2f", c.getMontantDemande()),
                            c.getDureeMois() > 0 ? c.getDureeMois() + " mois" : "-",
                            c.getMensualite() > 0 ? String.format("%,.2f", c.getMensualite()) : "-",
                            c.getStatut(),
                            c.getMotif()
                    });
                }
            } catch (Exception e) {
                System.err.println("Erreur historique crédits : " + e.getMessage());
            }
        }
    }

    public void rafraichir() {
        Client client = BanqueClientApp.getClientConnecte();
        if (client != null) {
            tfAge.setText(String.valueOf(client.getAge()));
            tfSalaire.setText(String.format(java.util.Locale.US, "%.2f", client.getSalaire()));
        }
        rafraichirHistorique();
    }
}
