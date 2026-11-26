package client;

import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Vue Swing professionnelle dédiée à l'opération de Retrait d'argent (Débit).
 * Intègre :
 * - Compte à débiter (Sélection)
 * - Solde actuel (Lecture seule)
 * - Date de l'opération (Automatique)
 * - Montant à retirer
 * - Mode de retrait (Guichet, GAB, Chèque, etc.)
 * - Nouveau solde estimé (Calculé en temps réel avec alerte si solde insuffisant)
 * - Motif facultatif
 * - Bouton de confirmation professionnel
 */
public class RetraitPanel extends JPanel {

    private final JComboBox<String> cbCompte;
    private final JTextField tfSoldeActuel;
    private final JTextField tfDateOperation;
    private final JTextField tfMontant;
    private final JComboBox<String> cbModeRetrait;
    private final JTextField tfMotif;

    // Composants d'estimation dynamique
    private final JLabel lblNouveauSoldeVal;
    private final JLabel lblVariationSolde;

    private double soldeActuelNumerique = 0.0;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    public RetraitPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UIUtils.COLOR_BG_LIGHT);
        setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel card = UIUtils.creerCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(740, 560));
        card.setMaximumSize(new Dimension(800, 580));

        // En-tête
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblTitre = new JLabel("Retrait d'argent (Débit)");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitre.setForeground(UIUtils.COLOR_NAVY_DARK);

        JLabel lblBadge = new JLabel("OPÉRATION DE DÉBIT");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblBadge.setOpaque(true);
        lblBadge.setBackground(new Color(254, 226, 226));
        lblBadge.setForeground(UIUtils.COLOR_DANGER);
        lblBadge.setBorder(new EmptyBorder(4, 10, 4, 10));

        pnlHeader.add(lblTitre, BorderLayout.WEST);
        pnlHeader.add(lblBadge, BorderLayout.EAST);

        JLabel lblSousTitre = new JLabel("Débitez votre compte bancaire en respectant la limite de votre solde disponible");
        lblSousTitre.setFont(UIUtils.FONT_REGULAR);
        lblSousTitre.setForeground(UIUtils.COLOR_TEXT_MUTED);

        // 1. Compte à débiter
        cbCompte = new JComboBox<>();
        cbCompte.setFont(UIUtils.FONT_BOLD);
        cbCompte.setBackground(UIUtils.COLOR_WHITE);
        cbCompte.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));

        // 2. Solde actuel (Lecture seule)
        tfSoldeActuel = UIUtils.creerTextField(15);
        tfSoldeActuel.setEditable(false);
        tfSoldeActuel.setFont(UIUtils.FONT_BOLD);
        tfSoldeActuel.setBackground(new Color(241, 245, 249));
        tfSoldeActuel.setForeground(UIUtils.COLOR_PRIMARY);

        // 3. Date de l'opération
        tfDateOperation = UIUtils.creerTextField(15);
        tfDateOperation.setEditable(false);
        tfDateOperation.setBackground(new Color(241, 245, 249));
        tfDateOperation.setForeground(UIUtils.COLOR_TEXT_DARK);
        tfDateOperation.setText(dateFormat.format(new Date()));

        // 4. Montant
        tfMontant = UIUtils.creerTextField(15);
        tfMontant.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tfMontant.setForeground(UIUtils.COLOR_NAVY_DARK);
        tfMontant.setCaretColor(UIUtils.COLOR_PRIMARY);

        // 5. Mode de retrait
        String[] modes = {
                "Au guichet (Espèces)",
                "Retrait par carte bancaire (GAB)",
                "Retrait par chèque bancaire",
                "Retrait express sans carte"
        };
        cbModeRetrait = new JComboBox<>(modes);
        cbModeRetrait.setFont(UIUtils.FONT_REGULAR);
        cbModeRetrait.setBackground(UIUtils.COLOR_WHITE);
        cbModeRetrait.setPreferredSize(new Dimension(Integer.MAX_VALUE, 38));

        // 6. Motif (facultatif)
        tfMotif = UIUtils.creerTextField(25);
        tfMotif.setText("Retrait pour dépenses courantes");

        // 7. Panneau interactif : Nouveau solde estimé après retrait
        JPanel pnlEstimation = new JPanel(new BorderLayout(10, 5));
        pnlEstimation.setBackground(new Color(254, 242, 242));
        pnlEstimation.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(252, 165, 165), 1),
                new EmptyBorder(12, 16, 12, 16)
        ));
        pnlEstimation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        pnlEstimation.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel pnlEstimText = new JPanel();
        pnlEstimText.setLayout(new BoxLayout(pnlEstimText, BoxLayout.Y_AXIS));
        pnlEstimText.setOpaque(false);

        JLabel lblEstimLib = new JLabel("NOUVEAU SOLDE ESTIMÉ APRÈS RETRAIT :");
        lblEstimLib.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblEstimLib.setForeground(new Color(153, 27, 27));

        lblVariationSolde = new JLabel("(Saisissez un montant pour actualiser l'estimation)");
        lblVariationSolde.setFont(UIUtils.FONT_SMALL);
        lblVariationSolde.setForeground(UIUtils.COLOR_TEXT_MUTED);

        pnlEstimText.add(lblEstimLib);
        pnlEstimText.add(Box.createVerticalStrut(2));
        pnlEstimText.add(lblVariationSolde);

        lblNouveauSoldeVal = new JLabel("0.00 DZD");
        lblNouveauSoldeVal.setFont(UIUtils.FONT_BIG_NUMBER);
        lblNouveauSoldeVal.setForeground(UIUtils.COLOR_DANGER);

        pnlEstimation.add(pnlEstimText, BorderLayout.WEST);
        pnlEstimation.add(lblNouveauSoldeVal, BorderLayout.EAST);

        // Écouteur en temps réel pour le retrait
        tfMontant.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualiserNouveauSoldeEstime(); }
            @Override public void removeUpdate(DocumentEvent e) { actualiserNouveauSoldeEstime(); }
            @Override public void changedUpdate(DocumentEvent e) { actualiserNouveauSoldeEstime(); }
        });

        // 8. Bouton de confirmation professionnel
        JButton btnValider = UIUtils.creerBouton("Confirmer et Exécuter le Retrait", UIUtils.COLOR_DANGER, UIUtils.COLOR_WHITE);
        btnValider.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnValider.setPreferredSize(new Dimension(Integer.MAX_VALUE, 44));
        btnValider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnValider.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnValider.addActionListener(e -> validerRetrait());

        // Grilles de formulaire
        JPanel pnlLigne1 = new JPanel(new GridLayout(1, 2, 16, 0));
        pnlLigne1.setOpaque(false);
        pnlLigne1.add(creerBlocFormulaire("Solde disponible actuel (lecture seule) :", tfSoldeActuel));
        pnlLigne1.add(creerBlocFormulaire("Date et heure de l'opération :", tfDateOperation));

        JPanel pnlLigne2 = new JPanel(new GridLayout(1, 2, 16, 0));
        pnlLigne2.setOpaque(false);
        pnlLigne2.add(creerBlocFormulaire("Montant à retirer (DZD) * :", tfMontant));
        pnlLigne2.add(creerBlocFormulaire("Mode de retrait * :", cbModeRetrait));

        // Assemblage vertical
        card.add(pnlHeader);
        card.add(Box.createVerticalStrut(3));
        card.add(lblSousTitre);
        card.add(Box.createVerticalStrut(18));

        card.add(creerBlocFormulaire("Compte bancaire à débiter :", cbCompte));
        card.add(Box.createVerticalStrut(12));
        card.add(pnlLigne1);
        card.add(Box.createVerticalStrut(12));
        card.add(pnlLigne2);
        card.add(Box.createVerticalStrut(14));
        card.add(pnlEstimation);
        card.add(Box.createVerticalStrut(12));
        card.add(creerBlocFormulaire("Motif ou remarque (facultatif) :", tfMotif));
        card.add(Box.createVerticalStrut(20));
        card.add(btnValider);

        JPanel pnlCentrage = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlCentrage.setOpaque(false);
        pnlCentrage.add(card);

        add(pnlCentrage, BorderLayout.NORTH);

        rafraichir();
    }

    private JPanel creerBlocFormulaire(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l = new JLabel(label);
        l.setFont(UIUtils.FONT_BOLD);
        l.setForeground(UIUtils.COLOR_TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        p.add(l);
        p.add(Box.createVerticalStrut(5));
        p.add(field);
        return p;
    }

    /**
     * Calcule automatiquement le solde restant et alerte immédiatement si le solde est insuffisant.
     */
    private void actualiserNouveauSoldeEstime() {
        String saisie = tfMontant.getText().trim().replace(',', '.');
        if (saisie.isEmpty()) {
            lblNouveauSoldeVal.setText(String.format("%,.2f DZD", soldeActuelNumerique));
            lblNouveauSoldeVal.setForeground(UIUtils.COLOR_NAVY_DARK);
            lblVariationSolde.setText("(En attente de saisie du montant)");
            lblVariationSolde.setForeground(UIUtils.COLOR_TEXT_MUTED);
            return;
        }

        try {
            double montant = Double.parseDouble(saisie);
            if (montant < 0) {
                lblNouveauSoldeVal.setText("Montant invalide");
                lblNouveauSoldeVal.setForeground(UIUtils.COLOR_DANGER);
                lblVariationSolde.setText("Le montant ne peut pas être négatif");
                lblVariationSolde.setForeground(UIUtils.COLOR_DANGER);
            } else if (montant > soldeActuelNumerique) {
                // Alerte visuelle immédiate
                double depassement = montant - soldeActuelNumerique;
                lblNouveauSoldeVal.setText("Solde insuffisant !");
                lblNouveauSoldeVal.setForeground(UIUtils.COLOR_DANGER);
                lblVariationSolde.setText("Dépassement de : " + String.format("%,.2f DZD", depassement) + " (Retrait impossible)");
                lblVariationSolde.setForeground(UIUtils.COLOR_DANGER);
            } else {
                double nouveau = soldeActuelNumerique - montant;
                lblNouveauSoldeVal.setText(String.format("%,.2f DZD", nouveau));
                lblNouveauSoldeVal.setForeground(new Color(22, 101, 52));
                lblVariationSolde.setText("- Débit de " + String.format("%,.2f DZD", montant) + " (Solde restant suffisant)");
                lblVariationSolde.setForeground(UIUtils.COLOR_TEXT_MUTED);
            }
        } catch (NumberFormatException ex) {
            lblNouveauSoldeVal.setText("Format invalide");
            lblNouveauSoldeVal.setForeground(UIUtils.COLOR_DANGER);
            lblVariationSolde.setText("Veuillez saisir un nombre valide");
            lblVariationSolde.setForeground(UIUtils.COLOR_DANGER);
        }
    }

    private void validerRetrait() {
        String montantStr = tfMontant.getText().trim().replace(',', '.');
        String mode = (String) cbModeRetrait.getSelectedItem();
        String motif = tfMotif.getText().trim();

        if (montantStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir le montant à retirer.", "Champ requis", JOptionPane.WARNING_MESSAGE);
            tfMontant.requestFocus();
            return;
        }

        double montant;
        try {
            montant = Double.parseDouble(montantStr);
            if (montant <= 0) {
                JOptionPane.showMessageDialog(this, "Le montant doit être strictement supérieur à zéro.", "Montant Invalide", JOptionPane.ERROR_MESSAGE);
                tfMontant.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer une valeur numérique valide.", "Format Invalide", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Compte compte = BanqueClientApp.getCompteClient();
        BanqueRemote service = BanqueClientApp.getServiceBancaire();

        if (compte == null || service == null) {
            JOptionPane.showMessageDialog(this, "Service bancaire indisponible.", "Erreur RMI", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // RÈGLE FORMELLE : Blocage si montant supérieur au solde disponible
        if (montant > compte.getSolde()) {
            JOptionPane.showMessageDialog(this,
                    "Retrait refusé : Solde insuffisant !\n\n" +
                    "• Solde disponible : " + String.format("%,.2f DZD\n", compte.getSolde()) +
                    "• Montant demandé : " + String.format("%,.2f DZD\n", montant) +
                    "• Dépassement : " + String.format("%,.2f DZD\n\n", (montant - compte.getSolde())) +
                    "Conformément aux règles bancaires, un compte ne peut pas être à découvert.",
                    "Solde Insuffisant",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        double nouveauEstime = soldeActuelNumerique - montant;

        // Dialogue récapitulatif
        int choix = JOptionPane.showConfirmDialog(this,
                "Confirmez-vous l'opération de retrait suivante ?\n\n" +
                "• Compte à débiter : " + UIUtils.formaterRip(compte.getNumeroCompte()) + "\n" +
                "• Date : " + tfDateOperation.getText() + "\n" +
                "• Mode : " + mode + "\n" +
                "• Montant : " + String.format("%,.2f DZD", montant) + "\n" +
                "• Solde actuel : " + String.format("%,.2f DZD", soldeActuelNumerique) + "\n" +
                "• Nouveau solde : " + String.format("%,.2f DZD", nouveauEstime) + "\n" +
                "• Motif : " + (motif.isEmpty() ? "Sans motif" : motif),
                "Confirmation de Retrait",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (choix != JOptionPane.YES_OPTION) {
            return;
        }

        String descriptionComplete = mode + (motif.isEmpty() ? "" : " - " + motif);

        try {
            boolean succes = service.effectuerRetrait(compte.getIdCompte(), montant, descriptionComplete);
            if (succes) {
                JOptionPane.showMessageDialog(this,
                        "Retrait de " + String.format("%,.2f DZD", montant) + " validé avec succès !\n" +
                        "Nouveau solde disponible : " + String.format("%,.2f DZD", nouveauEstime),
                        "Opération Réussie",
                        JOptionPane.INFORMATION_MESSAGE);

                tfMontant.setText("");
                BanqueClientApp.rafraichirToutesLesVues();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Échec du retrait : " + e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichir() {
        Compte compte = BanqueClientApp.getCompteClient();
        if (compte != null) {
            soldeActuelNumerique = compte.getSolde();
            tfSoldeActuel.setText(String.format("%,.2f DZD", soldeActuelNumerique));

            cbCompte.removeAllItems();
            cbCompte.addItem(compte.getTypeCompte() + " (RIP: " + UIUtils.formaterRip(compte.getNumeroCompte()) + ")");

            tfDateOperation.setText(dateFormat.format(new Date()));
            actualiserNouveauSoldeEstime();
        }
    }
}
