package client;

import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vue Swing de Virement Instantané TrustPay (Format BaridiMob RIP).
 * Permet d'envoyer de l'argent vers un destinataire en saisissant son RIP 20 chiffres et le montant.
 */
public class VirementPanel extends JPanel {

    private final JTextField tfRipDestinataire;
    private final JTextField tfMontant;
    private final JTextField tfMotif;
    private final JLabel lblSoldeActuel;

    public VirementPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel card = UIUtils.creerCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setMaximumSize(new Dimension(680, 540));

        JLabel lblTitre = new JLabel("Virement Bancaire (Par RIP BaridiMob)");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitre.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSousTitre = new JLabel("Transférez instantanément des fonds en indiquant le numéro RIP (20 chiffres) du bénéficiaire");
        lblSousTitre.setFont(UIUtils.FONT_SMALL);
        lblSousTitre.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSousTitre.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Carte Solde disponible
        JPanel pnlSolde = new JPanel(new BorderLayout());
        pnlSolde.setBackground(new Color(240, 249, 255));
        pnlSolde.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIUtils.COLOR_PRIMARY, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        pnlSolde.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        pnlSolde.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLibSolde = new JLabel("VOTRE SOLDE DISPONIBLE AU TRANSFERT :");
        lblLibSolde.setFont(UIUtils.FONT_BOLD);
        lblLibSolde.setForeground(UIUtils.COLOR_NAVY_DARK);

        lblSoldeActuel = new JLabel("0.00 DZD");
        lblSoldeActuel.setFont(UIUtils.FONT_BIG_NUMBER);
        lblSoldeActuel.setForeground(UIUtils.COLOR_PRIMARY);

        pnlSolde.add(lblLibSolde, BorderLayout.WEST);
        pnlSolde.add(lblSoldeActuel, BorderLayout.EAST);

        // Formulaire BaridiMob Style
        tfRipDestinataire = UIUtils.creerTextField(20);
        tfRipDestinataire.setFont(UIUtils.FONT_RIP);
        tfRipDestinataire.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfRipDestinataire.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfRipDestinataire.setText("00799999002024000292"); // RIP de Kaddour Sarah pour test immédiat

        tfMontant = UIUtils.creerTextField(15);
        tfMontant.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfMontant.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfMontant.setText("3000.00");

        tfMotif = UIUtils.creerTextField(20);
        tfMotif.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfMotif.setAlignmentX(Component.LEFT_ALIGNMENT);
        tfMotif.setText("Virement BaridiMob");

        JButton btnValider = UIUtils.creerBouton("Confirmer et Envoyer les Fonds", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnValider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnValider.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnValider.addActionListener(e -> validerVirement());

        // Assemblage
        card.add(lblTitre);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSousTitre);
        card.add(Box.createVerticalStrut(18));
        card.add(pnlSolde);
        card.add(Box.createVerticalStrut(20));

        card.add(creerLabel("Numéro RIP du Destinataire (20 chiffres BaridiMob) :"));
        card.add(Box.createVerticalStrut(6));
        card.add(tfRipDestinataire);
        card.add(Box.createVerticalStrut(12));

        card.add(creerLabel("Montant du transfert (DZD) :"));
        card.add(Box.createVerticalStrut(6));
        card.add(tfMontant);
        card.add(Box.createVerticalStrut(12));

        card.add(creerLabel("Motif / Remarque :"));
        card.add(Box.createVerticalStrut(6));
        card.add(tfMotif);
        card.add(Box.createVerticalStrut(22));

        card.add(btnValider);

        JPanel pnlCentrage = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlCentrage.setOpaque(false);
        pnlCentrage.add(card);

        add(pnlCentrage, BorderLayout.NORTH);

        rafraichir();
    }

    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(UIUtils.FONT_BOLD);
        l.setForeground(UIUtils.COLOR_TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void validerVirement() {
        String ripDest = tfRipDestinataire.getText().replaceAll("[\\s-]+", "").trim();
        String montantStr = tfMontant.getText().trim().replace(',', '.');
        String motif = tfMotif.getText().trim();

        if (ripDest.isEmpty() || montantStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez renseigner le RIP destinataire et le montant.", "Champs requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Compte compte = BanqueClientApp.getCompteClient();
        BanqueRemote service = BanqueClientApp.getServiceBancaire();

        if (compte == null || service == null) {
            JOptionPane.showMessageDialog(this, "Service TrustPay indisponible.", "Erreur RMI", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Vérification : Interdiction formelle de virer vers son propre compte
        if (ripDest.equals(compte.getNumeroCompte().replaceAll("[\\s-]+", ""))) {
            JOptionPane.showMessageDialog(this, 
                    "Opération impossible : vous ne pouvez pas effectuer un virement vers votre propre compte bancaire.", 
                    "Opération non autorisée", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(montantStr);
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant doit être supérieur à zéro.", "Erreur montant", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer une valeur numérique valide.", "Erreur format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (montant > compte.getSolde()) {
            JOptionPane.showMessageDialog(this,
                    "Virement refusé : Solde insuffisant !\n\n" +
                    "Solde disponible : " + String.format("%,.2f DZD\n", compte.getSolde()) +
                    "Montant demandé : " + String.format("%,.2f DZD\n", montant),
                    "Solde Insuffisant",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmez-vous l'envoi des fonds via BaridiMob RIP ?\n\n" +
                "- RIP Destinataire : " + UIUtils.formaterRip(ripDest) + "\n" +
                "- Montant : " + String.format("%,.2f DZD\n", montant) +
                "- Motif : " + (motif.isEmpty() ? "Virement standard" : motif) + "\n\n" +
                "Le compte destinataire sera immédiatement crédité.",
                "Confirmation du Virement BaridiMob",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean succes = service.effectuerVirement(compte.getIdCompte(), ripDest, montant, motif);
            if (succes) {
                JOptionPane.showMessageDialog(this,
                        "Virement BaridiMob de " + String.format("%,.2f DZD", montant) + " transmis avec succès !\n\n" +
                        "Bénéficiaire crédité : " + UIUtils.formaterRip(ripDest) + "\n" +
                        "Votre solde a été mis à jour instantanément.",
                        "Virement Exécuté",
                        JOptionPane.INFORMATION_MESSAGE);

                tfMontant.setText("");
                tfMotif.setText("");
                BanqueClientApp.rafraichirToutesLesVues();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Échec du virement :\n" + e.getMessage(),
                    "Erreur de Transfert",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichir() {
        Compte compte = BanqueClientApp.getCompteClient();
        if (compte != null) {
            lblSoldeActuel.setText(String.format("%,.2f DZD", compte.getSolde()));
        }
    }
}
