package client;

import model.Client;
import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.text.SimpleDateFormat;

/**
 * Vue Swing de Consultation du Compte & Profil TrustPay.
 * Affiche les coordonnées du client (Âge = 22 ans), le RIP BaridiMob (20 chiffres)
 * et les contre-valeurs en devises étrangères.
 */
public class AccountPanel extends JPanel {

    private final JLabel lblNom;
    private final JLabel lblPrenom;
    private final JLabel lblAge;
    private final JLabel lblSalaire;
    private final JLabel lblEmail;

    private final JLabel lblRipFormate;
    private final JLabel lblSoldeDZD;
    private final JLabel lblSoldeEUR;
    private final JLabel lblSoldeUSD;
    private final JLabel lblTypeCompte;
    private final JLabel lblDateOuverture;
    private String rawRip = "";

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public AccountPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel pnlConteneur = new JPanel(new GridLayout(1, 2, 20, 0));
        pnlConteneur.setOpaque(false);

        // --- CARTE GAUCHE : Profil Personnel ---
        JPanel cardClient = UIUtils.creerCardPanel();
        cardClient.setLayout(new BoxLayout(cardClient, BoxLayout.Y_AXIS));

        JLabel lblTitreClient = new JLabel("Profil & Coordonnées Client");
        lblTitreClient.setFont(UIUtils.FONT_TITLE);
        lblTitreClient.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreClient.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubClient = new JLabel("Informations certifiées conformes TrustPay");
        lblSubClient.setFont(UIUtils.FONT_SMALL);
        lblSubClient.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSubClient.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardClient.add(lblTitreClient);
        cardClient.add(Box.createVerticalStrut(3));
        cardClient.add(lblSubClient);
        cardClient.add(Box.createVerticalStrut(20));

        cardClient.add(creerLigneInfo("Nom de famille :", lblNom = new JLabel("-")));
        cardClient.add(Box.createVerticalStrut(14));
        cardClient.add(creerLigneInfo("Prénom :", lblPrenom = new JLabel("-")));
        cardClient.add(Box.createVerticalStrut(14));
        cardClient.add(creerLigneInfo("Âge :", lblAge = new JLabel("22 ans")));
        cardClient.add(Box.createVerticalStrut(14));
        cardClient.add(creerLigneInfo("Salaire mensuel :", lblSalaire = new JLabel("-")));
        cardClient.add(Box.createVerticalStrut(14));
        cardClient.add(creerLigneInfo("Email de contact :", lblEmail = new JLabel("-")));
        cardClient.add(Box.createVerticalGlue());

        // --- CARTE DROITE : Détails Bancaires & RIP BaridiMob ---
        JPanel cardCompte = UIUtils.creerCardPanel();
        cardCompte.setLayout(new BoxLayout(cardCompte, BoxLayout.Y_AXIS));

        JLabel lblTitreCompte = new JLabel("Relevé d'Identité Postale / Bancaire (RIP)");
        lblTitreCompte.setFont(UIUtils.FONT_TITLE);
        lblTitreCompte.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitreCompte.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubCompte = new JLabel("Format Algérien 20 chiffres compatible BaridiMob");
        lblSubCompte.setFont(UIUtils.FONT_SMALL);
        lblSubCompte.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSubCompte.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardCompte.add(lblTitreCompte);
        cardCompte.add(Box.createVerticalStrut(3));
        cardCompte.add(lblSubCompte);
        cardCompte.add(Box.createVerticalStrut(16));

        // Bloc spécial RIP avec bouton Copier
        JPanel pnlRipBox = new JPanel(new BorderLayout(10, 0));
        pnlRipBox.setBackground(new Color(241, 245, 249));
        pnlRipBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_BORDER, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        pnlRipBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlRipBox.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblRipFormate = new JLabel("007 99999 0000000000 00");
        lblRipFormate.setFont(UIUtils.FONT_RIP);
        lblRipFormate.setForeground(UIUtils.COLOR_NAVY_DARK);

        JButton btnCopierRip = UIUtils.creerBouton("Copier", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnCopierRip.setFont(UIUtils.FONT_SMALL);
        btnCopierRip.addActionListener(e -> {
            StringSelection selection = new StringSelection(rawRip.replaceAll("[\\s-]+", ""));
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
            JOptionPane.showMessageDialog(this, "Numéro RIP BaridiMob copié :\n" + rawRip, "Copié", JOptionPane.INFORMATION_MESSAGE);
        });

        pnlRipBox.add(lblRipFormate, BorderLayout.WEST);
        pnlRipBox.add(btnCopierRip, BorderLayout.EAST);

        cardCompte.add(pnlRipBox);
        cardCompte.add(Box.createVerticalStrut(16));

        cardCompte.add(creerLigneInfo("Type de Compte :", lblTypeCompte = new JLabel("-")));
        cardCompte.add(Box.createVerticalStrut(12));
        cardCompte.add(creerLigneInfo("Date d'ouverture :", lblDateOuverture = new JLabel("-")));
        cardCompte.add(Box.createVerticalStrut(16));

        // Bloc Solde en DZD
        JPanel pnlSoldeDZD = new JPanel(new BorderLayout());
        pnlSoldeDZD.setBackground(new Color(240, 249, 255));
        pnlSoldeDZD.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_PRIMARY, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        pnlSoldeDZD.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        pnlSoldeDZD.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLibSolde = new JLabel("SOLDE ACTUEL :");
        lblLibSolde.setFont(UIUtils.FONT_BOLD);
        lblLibSolde.setForeground(UIUtils.COLOR_NAVY_DARK);

        lblSoldeDZD = new JLabel("0.00 DZD");
        lblSoldeDZD.setFont(UIUtils.FONT_BIG_NUMBER);
        lblSoldeDZD.setForeground(UIUtils.COLOR_PRIMARY);

        pnlSoldeDZD.add(lblLibSolde, BorderLayout.WEST);
        pnlSoldeDZD.add(lblSoldeDZD, BorderLayout.EAST);

        cardCompte.add(pnlSoldeDZD);
        cardCompte.add(Box.createVerticalStrut(14));

        cardCompte.add(creerLigneInfo("Équivalent en Euro (EUR) :", lblSoldeEUR = new JLabel("-")));
        cardCompte.add(Box.createVerticalStrut(10));
        cardCompte.add(creerLigneInfo("Équivalent en Dollar (USD) :", lblSoldeUSD = new JLabel("-")));
        cardCompte.add(Box.createVerticalGlue());

        pnlConteneur.add(cardClient);
        pnlConteneur.add(cardCompte);

        add(pnlConteneur, BorderLayout.CENTER);

        rafraichir();
    }

    private JPanel creerLigneInfo(String libelle, JLabel valLabel) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(libelle);
        lbl.setFont(UIUtils.FONT_BOLD);
        lbl.setForeground(UIUtils.COLOR_TEXT_MUTED);

        valLabel.setFont(UIUtils.FONT_REGULAR);
        valLabel.setForeground(UIUtils.COLOR_TEXT_DARK);

        p.add(lbl, BorderLayout.WEST);
        p.add(valLabel, BorderLayout.EAST);
        return p;
    }

    public void rafraichir() {
        Client client = BanqueClientApp.getClientConnecte();
        Compte compte = BanqueClientApp.getCompteClient();

        if (client != null) {
            lblNom.setText(client.getNom());
            lblPrenom.setText(client.getPrenom());
            lblAge.setText(client.getAge() + " ans");
            lblSalaire.setText(String.format("%,.2f DZD", client.getSalaire()));
            lblEmail.setText(client.getEmail());
        }

        if (compte != null) {
            rawRip = compte.getNumeroCompte();
            lblRipFormate.setText(UIUtils.formaterRip(rawRip));
            lblTypeCompte.setText(compte.getTypeCompte() + " (Particulier)");
            lblDateOuverture.setText(compte.getDateOuverture() != null ? dateFormat.format(compte.getDateOuverture()) : "---");
            lblSoldeDZD.setText(String.format("%,.2f DZD", compte.getSolde()));

            BanqueRemote service = BanqueClientApp.getServiceBancaire();
            if (service != null) {
                try {
                    double eur = service.convertirDevise(compte.getSolde(), "DZD", "EUR");
                    double usd = service.convertirDevise(compte.getSolde(), "DZD", "USD");
                    lblSoldeEUR.setText(String.format("%,.2f €", eur));
                    lblSoldeUSD.setText(String.format("%,.2f $", usd));
                } catch (Exception e) {
                    lblSoldeEUR.setText("Taux indisponible");
                    lblSoldeUSD.setText("Taux indisponible");
                }
            }
        }
    }
}
