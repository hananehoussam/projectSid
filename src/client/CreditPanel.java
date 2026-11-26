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
 * Interface professionnelle de type simulateur bancaire en ligne :
 * - Informations certifiées de l'emprunteur (nom, âge, salaire) chargées automatiquement.
 * - Saisie du montant souhaité et de l'objet du prêt.
 * - Traitement et règles prudentielles exécutés en arrière-plan par le serveur RMI.
 * - Affichage de la décision et de l'échéancier d'amortissement complet.
 */
public class CreditPanel extends JPanel {

    // Profil demandeur certifié (chargé automatiquement)
    private final JLabel lblDemandeurNom;
    private final JLabel lblDemandeurDetails;

    // Champs de saisie
    private final JTextField tfMontantCredit;
    private final JComboBox<String> cbObjetCredit;

    // Panneau de décision
    private final JLabel lblStatutBadge;
    private final JLabel lblDetailDuree;
    private final JLabel lblDetailMensualite;
    private final JLabel lblDetailTaux;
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

        // 1. Haut : Formulaire de simulation à gauche + Décision à droite
        JPanel pnlHaut = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlHaut.setBackground(UIUtils.COLOR_BG_LIGHT);
        pnlHaut.setPreferredSize(new Dimension(0, 310));

        // --- CARTE GAUCHE : FORMULAIRE DE SIMULATION ---
        JPanel cardForm = UIUtils.creerCardPanel();
        cardForm.setLayout(new BoxLayout(cardForm, BoxLayout.Y_AXIS));

        JLabel lblTitreForm = new JLabel("Simulateur & Demande de Crédit");
        lblTitreForm.setFont(UIUtils.FONT_TITLE);
        lblTitreForm.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSousTitreForm = new JLabel("Estimez vos mensualités et financez vos projets en ligne");
        lblSousTitreForm.setFont(UIUtils.FONT_SMALL);
        lblSousTitreForm.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSousTitreForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Bloc Profil Emprunteur (automatique et certifié)
        JPanel pnlProfil = new JPanel(new GridLayout(2, 1, 3, 3));
        pnlProfil.setBackground(new Color(248, 250, 252));
        pnlProfil.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_BORDER, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        pnlProfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        pnlProfil.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDemandeurNom = new JLabel("Demandeur : -");
        lblDemandeurNom.setFont(UIUtils.FONT_BOLD);
        lblDemandeurNom.setForeground(UIUtils.COLOR_NAVY_DARK);

        lblDemandeurDetails = new JLabel("Profil certifié : -");
        lblDemandeurDetails.setFont(UIUtils.FONT_SMALL);
        lblDemandeurDetails.setForeground(UIUtils.COLOR_TEXT_MUTED);

        pnlProfil.add(lblDemandeurNom);
        pnlProfil.add(lblDemandeurDetails);

        // Champs de simulation
        tfMontantCredit = UIUtils.creerTextField(12);
        tfMontantCredit.setText("200000.00");
        tfMontantCredit.setFont(new Font("Segoe UI", Font.BOLD, 14));

        cbObjetCredit = new JComboBox<>(new String[]{
                "Crédit à la consommation",
                "Équipement ménager / High-Tech",
                "Véhicule / Automobile",
                "Travaux et Aménagement",
                "Financement de projet personnel"
        });
        cbObjetCredit.setFont(UIUtils.FONT_REGULAR);
        cbObjetCredit.setBackground(UIUtils.COLOR_WHITE);
        cbObjetCredit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton btnEvaluer = UIUtils.creerBouton("Simuler et Déposer la Demande", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnEvaluer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnEvaluer.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEvaluer.addActionListener(e -> evaluerDemandeCredit());

        cardForm.add(lblTitreForm);
        cardForm.add(Box.createVerticalStrut(3));
        cardForm.add(lblSousTitreForm);
        cardForm.add(Box.createVerticalStrut(12));

        cardForm.add(pnlProfil);
        cardForm.add(Box.createVerticalStrut(10));

        cardForm.add(creerLigneForm("Montant souhaité (DZD) * :", tfMontantCredit));
        cardForm.add(Box.createVerticalStrut(8));
        cardForm.add(creerLigneForm("Objet du financement :", cbObjetCredit));
        cardForm.add(Box.createVerticalStrut(14));
        cardForm.add(btnEvaluer);

        // --- CARTE DROITE : DÉCISION & CONDITIONS ---
        JPanel pnlResultat = UIUtils.creerCardPanel();
        pnlResultat.setLayout(new BoxLayout(pnlResultat, BoxLayout.Y_AXIS));

        JLabel lblTitreRes = new JLabel("Décision & Modalités de Financement");
        lblTitreRes.setFont(UIUtils.FONT_TITLE);
        lblTitreRes.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreRes.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblStatutBadge = new JLabel("EN ATTENTE DE SIMULATION", SwingConstants.CENTER);
        lblStatutBadge.setFont(UIUtils.FONT_BOLD);
        lblStatutBadge.setOpaque(true);
        lblStatutBadge.setBackground(UIUtils.COLOR_BG_LIGHT);
        lblStatutBadge.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblStatutBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblStatutBadge.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblStatutBadge.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        lblDetailDuree = creerLabelDetail("Durée de remboursement : -");
        lblDetailMensualite = creerLabelDetail("Mensualité estimée : -");
        lblDetailTaux = creerLabelDetail("Taux d'intérêt annuel appliqué : 5.5 %");
        lblDetailTotal = creerLabelDetail("Montant total à rembourser : -");

        taMotif = new JTextArea("Indiquez le montant souhaité et cliquez sur 'Simuler et Déposer la Demande' pour évaluer votre financement.");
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
        pnlResultat.add(lblDetailTaux);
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

        String[] colsAmort = {"N° Échéance", "Mensualité (DZD)", "Part Capital (DZD)", "Part Intérêt (DZD)", "Capital Restant Dû (DZD)"};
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

        String[] colsHisto = {"N° Dossier", "Date", "Montant Demandé (DZD)", "Durée (Mois)", "Mensualité (DZD)", "Statut", "Observations"};
        modelHistorique = new DefaultTableModel(colsHisto, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tableHisto = new JTable(modelHistorique);
        UIUtils.styliserTableau(tableHisto);
        JScrollPane scrollHisto = new JScrollPane(tableHisto);
        scrollHisto.setBorder(BorderFactory.createEmptyBorder());
        pnlHisto.add(scrollHisto, BorderLayout.CENTER);

        tabbedPane.addTab("Échéancier & Tableau d'Amortissement", pnlAmort);
        tabbedPane.addTab("Historique de vos Demandes de Prêt", pnlHisto);

        add(pnlHaut, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        rafraichir();
    }

    private JPanel creerLigneForm(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(UIUtils.COLOR_WHITE);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(UIUtils.FONT_BOLD);
        l.setPreferredSize(new Dimension(190, 30));
        l.setForeground(UIUtils.COLOR_TEXT_DARK);

        p.add(l, BorderLayout.WEST);
        p.add(comp, BorderLayout.CENTER);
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
            JOptionPane.showMessageDialog(this, "Session client ou service bancaire indisponible.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            double montant = Double.parseDouble(tfMontantCredit.getText().trim().replace(',', '.'));

            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant demandé doit être strictement supérieur à zéro.", "Erreur", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Utilise automatiquement les coordonnées certifiées du profil client connecté
            ResultatCredit res = service.simulerEtDemanderCredit(client.getIdClient(), client.getAge(), client.getSalaire(), montant);
            modelAmortissement.setRowCount(0);

            if (res.isAccorde()) {
                lblStatutBadge.setText("DOSSIER ACCORDÉ");
                lblStatutBadge.setBackground(UIUtils.COLOR_SUCCESS);
                lblStatutBadge.setForeground(UIUtils.COLOR_WHITE);

                lblDetailDuree.setText(String.format("Durée de remboursement : %d mois", res.getDureeMois()));
                lblDetailMensualite.setText(String.format("Mensualité estimée : %,.2f DZD / mois", res.getMensualite()));
                lblDetailTaux.setText(String.format("Taux d'intérêt annuel appliqué : %.1f %%", res.getTauxAnnuel()));
                lblDetailTotal.setText(String.format("Montant total à rembourser : %,.2f DZD", res.getMontantTotalRembourser()));
                taMotif.setText(res.getMotif());

                // Remplissage du tableau d'amortissement
                if (res.getAmortissements() != null) {
                    for (EcheanceAmortissement ech : res.getAmortissements()) {
                        modelAmortissement.addRow(new Object[]{
                                "Échéance " + ech.getNumeroMois(),
                                String.format("%,.2f", ech.getMensualite()),
                                String.format("%,.2f", ech.getPartCapital()),
                                String.format("%,.2f", ech.getPartInteret()),
                                String.format("%,.2f", ech.getCapitalRestantDu())
                        });
                    }
                }

                tabbedPane.setSelectedIndex(0);

                JOptionPane.showMessageDialog(this,
                        "Félicitations ! Votre demande de crédit a été ACCORDÉE.\n\n" +
                        "• Montant accordé : " + String.format("%,.2f DZD\n", res.getMontantDemande()) +
                        "• Durée : " + res.getDureeMois() + " mois\n" +
                        "• Mensualité : " + String.format("%,.2f DZD / mois\n", res.getMensualite()) +
                        "• Taux appliqué : " + String.format("%.1f %%\n\n", res.getTauxAnnuel()) +
                        "L'échéancier détaillé est consultable ci-dessous.",
                        "Crédit Accordé",
                        JOptionPane.INFORMATION_MESSAGE);

            } else {
                lblStatutBadge.setText("DEMANDE NON ÉLIGIBLE");
                lblStatutBadge.setBackground(UIUtils.COLOR_DANGER);
                lblStatutBadge.setForeground(UIUtils.COLOR_WHITE);

                lblDetailDuree.setText("Durée : Non applicable");
                lblDetailMensualite.setText("Mensualité : Non applicable");
                lblDetailTotal.setText("Total à rembourser : Non applicable");
                taMotif.setText(res.getMotif());

                JOptionPane.showMessageDialog(this,
                        "Votre demande de prêt ne peut pas être accordée.\n\n" +
                        "Motif : " + res.getMotif(),
                        "Décision de Financement",
                        JOptionPane.WARNING_MESSAGE);
            }

            rafraichirHistorique();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner un montant numérique valide.", "Montant Invalide", JOptionPane.ERROR_MESSAGE);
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
            lblDemandeurNom.setText("Demandeur : " + client.getNomComplet() + " (Profil certifié)");
            lblDemandeurDetails.setText("Âge : " + client.getAge() + " ans   •   Salaire certifié : " + String.format("%,.2f DZD", client.getSalaire()));
        }
        rafraichirHistorique();
    }
}
