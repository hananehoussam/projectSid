package client;

import model.Client;
import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vue Swing d'Inscription et Création d'un Nouveau Compte TrustPay.
 * Conforme au barème universitaire (Section C - 1 point) :
 * - Nom et prénom
 * - Âge
 * - Salaire
 * - Email
 * - Mot de passe
 * - Numéro de compte RIP (20 chiffres) généré automatiquement
 * - Enregistrement et persistance dans la base de données SQLite (banque.db)
 */
public class RegisterView extends JPanel {

    private final JTextField tfNom;
    private final JTextField tfPrenom;
    private final JTextField tfAge;
    private final JTextField tfSalaire;
    private final JTextField tfEmail;
    private final JPasswordField tfPassword;
    private final JLabel lblMessage;

    public RegisterView() {
        setLayout(new GridBagLayout());
        setBackground(UIUtils.COLOR_BG_LIGHT);

        JPanel card = UIUtils.creerCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(520, 650));
        card.setBorder(new EmptyBorder(26, 36, 26, 36));

        // En-tête
        JLabel lblTitre = new JLabel("Ouvrir un Nouveau Compte TrustPay", SwingConstants.CENTER);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitre.setForeground(UIUtils.COLOR_NAVY_DARK);
        lblTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSousTitre = new JLabel("Un numéro RIP BaridiMob (20 chiffres) vous sera automatiquement attribué", SwingConstants.CENTER);
        lblSousTitre.setFont(UIUtils.FONT_SMALL);
        lblSousTitre.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblSousTitre.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Noms
        JPanel pnlNoms = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlNoms.setOpaque(false);
        pnlNoms.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        pnlNoms.add(creerChamp("Nom de famille * :", tfNom = UIUtils.creerTextField(10)));
        pnlNoms.add(creerChamp("Prénom * :", tfPrenom = UIUtils.creerTextField(10)));

        // Âge et Salaire
        JPanel pnlAgeSalaire = new JPanel(new GridLayout(1, 2, 12, 0));
        pnlAgeSalaire.setOpaque(false);
        pnlAgeSalaire.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        pnlAgeSalaire.add(creerChamp("Âge (ex: 24 ans) * :", tfAge = UIUtils.creerTextField(5)));
        pnlAgeSalaire.add(creerChamp("Salaire mensuel (DZD) * :", tfSalaire = UIUtils.creerTextField(10)));

        // Email et Mot de passe
        JPanel pnlEmail = creerChamp("Adresse Email unique * :", tfEmail = UIUtils.creerTextField(20));
        JPanel pnlPass = creerChamp("Mot de passe sécurisé * :", tfPassword = UIUtils.creerPasswordField(20));

        lblMessage = new JLabel(" ");
        lblMessage.setFont(UIUtils.FONT_SMALL);
        lblMessage.setForeground(UIUtils.COLOR_DANGER);
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Boutons d'action
        JPanel pnlActions = new JPanel(new GridLayout(1, 2, 10, 0));
        pnlActions.setOpaque(false);
        pnlActions.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JButton btnExemple = UIUtils.creerBouton("Exemple Automatique", new Color(241, 245, 249), UIUtils.COLOR_TEXT_DARK);
        btnExemple.setFont(UIUtils.FONT_SMALL);
        btnExemple.addActionListener(e -> remplirChampsExemple());

        JButton btnValider = UIUtils.creerBouton("Créer et Enregistrer", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnValider.addActionListener(e -> validerInscription());

        pnlActions.add(btnExemple);
        pnlActions.add(btnValider);

        JButton btnRetour = UIUtils.creerBouton("Retour à la connexion", UIUtils.COLOR_BG_LIGHT, UIUtils.COLOR_TEXT_MUTED);
        btnRetour.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnRetour.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRetour.addActionListener(e -> BanqueClientApp.afficherVueConnexion());

        // Assemblage
        card.add(lblTitre);
        card.add(Box.createVerticalStrut(4));
        card.add(lblSousTitre);
        card.add(Box.createVerticalStrut(18));

        card.add(pnlNoms);
        card.add(Box.createVerticalStrut(10));
        card.add(pnlAgeSalaire);
        card.add(Box.createVerticalStrut(10));
        card.add(pnlEmail);
        card.add(Box.createVerticalStrut(10));
        card.add(pnlPass);
        card.add(Box.createVerticalStrut(10));

        card.add(lblMessage);
        card.add(Box.createVerticalStrut(10));

        card.add(pnlActions);
        card.add(Box.createVerticalStrut(8));
        card.add(btnRetour);

        add(card);
    }

    private void remplirChampsExemple() {
        int randomSuffix = 100 + (int)(Math.random() * 899);
        tfNom.setText("Benziane");
        tfPrenom.setText("Ryad");
        tfAge.setText("24");
        tfSalaire.setText("82000.00");
        tfEmail.setText("ryad" + randomSuffix + "@trustpay.dz");
        tfPassword.setText("password123");
        lblMessage.setText("Champs pré-remplis pour test rapide.");
        lblMessage.setForeground(UIUtils.COLOR_PRIMARY);
    }

    private JPanel creerChamp(String label, JComponent field) {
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
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    private void validerInscription() {
        String nom = tfNom.getText().trim();
        String prenom = tfPrenom.getText().trim();
        String ageStr = tfAge.getText().trim();
        String salaireStr = tfSalaire.getText().trim();
        String email = tfEmail.getText().trim();
        String pass = new String(tfPassword.getPassword());

        if (nom.isEmpty() || prenom.isEmpty() || ageStr.isEmpty() || salaireStr.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            lblMessage.setForeground(UIUtils.COLOR_DANGER);
            lblMessage.setText("Tous les champs sont requis.");
            return;
        }

        int age;
        double salaire;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 18) {
                lblMessage.setForeground(UIUtils.COLOR_DANGER);
                lblMessage.setText("L'âge légal minimum pour ouvrir un compte est de 18 ans.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setForeground(UIUtils.COLOR_DANGER);
            lblMessage.setText("L'âge doit être un entier valide.");
            return;
        }

        try {
            salaire = Double.parseDouble(salaireStr);
            if (salaire < 0) {
                lblMessage.setForeground(UIUtils.COLOR_DANGER);
                lblMessage.setText("Le salaire doit être positif.");
                return;
            }
        } catch (NumberFormatException e) {
            lblMessage.setForeground(UIUtils.COLOR_DANGER);
            lblMessage.setText("Le salaire doit être un nombre valide.");
            return;
        }

        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        if (service == null) {
            boolean reconnecte = BanqueClientApp.initConnectionRMI();
            if (!reconnecte) {
                lblMessage.setForeground(UIUtils.COLOR_DANGER);
                lblMessage.setText("Connexion au serveur RMI impossible (port 1099).");
                return;
            }
            service = BanqueClientApp.getServiceBancaire();
        }

        try {
            lblMessage.setForeground(UIUtils.COLOR_TEXT_MUTED);
            lblMessage.setText("Enregistrement en base SQLite et attribution du RIP...");

            // Appel distant RMI : enregistrement en base SQLite et génération unique du RIP
            Compte nouveauCompte = service.creerCompteEtClient(nom, prenom, age, salaire, email, pass);
            String ripFormate = UIUtils.formaterRip(nouveauCompte.getNumeroCompte());

            String messageSucces = "Compte TrustPay créé et enregistré avec succès !\n\n" +
                    "• Titulaire : " + prenom + " " + nom + " (" + age + " ans)\n" +
                    "• Salaire déclaré : " + String.format("%,.2f DZD", salaire) + "\n" +
                    "• Email : " + email + "\n" +
                    "• RIP BaridiMob (20 chiffres) attribué :\n" +
                    "  >> " + ripFormate + " <<\n" +
                    "• Solde initial : 0.00 DZD\n" +
                    "• Base de données : Sauvegardé dans SQLite (banque.db)\n\n" +
                    "Souhaitez-vous vous connecter directement à ce nouveau compte ?";

            int choix = JOptionPane.showConfirmDialog(this,
                    messageSucces,
                    "Compte Enregistré avec Succès",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);

            if (choix == JOptionPane.YES_OPTION) {
                // Connexion immédiate
                Client clientConnecte = service.authentifier(email, pass);
                if (clientConnecte != null) {
                    BanqueClientApp.afficherDashboard(clientConnecte, nouveauCompte);
                    return;
                }
            }

            // Sinon retour à la page de connexion avec l'email pré-rempli
            BanqueClientApp.afficherVueConnexion(email);

        } catch (Exception e) {
            lblMessage.setForeground(UIUtils.COLOR_DANGER);
            lblMessage.setText("Erreur : " + e.getMessage());
        }
    }
}
