package client;

import model.Client;
import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Vue Swing de Connexion TrustPay.
 * Design moderne style Fintech avec authentification par email et mot de passe.
 */
public class LoginView extends JPanel {

    private final JTextField tfEmail;
    private final JPasswordField tfPassword;
    private final JLabel lblMessage;

    public LoginView() {
        this("hanane.bensalm@email.com");
    }

    public LoginView(String prefillEmail) {
        setLayout(new GridBagLayout());
        setBackground(UIUtils.COLOR_BG_LIGHT);

        // Carte centrale moderne
        JPanel card = UIUtils.creerCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(440, 520));
        card.setBorder(new EmptyBorder(32, 40, 32, 40));

        // Logo TrustPay
        JLabel lblLogo = new JLabel("TRUSTPAY", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblLogo.setForeground(UIUtils.COLOR_PRIMARY);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTag = new JLabel("PLATEFORME BANCAIRE & RIP BARIDIMOB", SwingConstants.CENTER);
        lblTag.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTag.setForeground(UIUtils.COLOR_CYAN_ACCENT);
        lblTag.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblInstruction = new JLabel("Connectez-vous à votre espace financier", SwingConstants.CENTER);
        lblInstruction.setFont(UIUtils.FONT_REGULAR);
        lblInstruction.setForeground(UIUtils.COLOR_TEXT_MUTED);
        lblInstruction.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Formulaire Email
        JLabel lblEmail = new JLabel("Adresse Email :");
        lblEmail.setFont(UIUtils.FONT_BOLD);
        lblEmail.setForeground(UIUtils.COLOR_TEXT_DARK);
        lblEmail.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfEmail = UIUtils.creerTextField(20);
        tfEmail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        tfEmail.setText(prefillEmail != null ? prefillEmail : "hanane.bensalm@email.com");

        // Formulaire Mot de passe
        JLabel lblPassword = new JLabel("Mot de passe :");
        lblPassword.setFont(UIUtils.FONT_BOLD);
        lblPassword.setForeground(UIUtils.COLOR_TEXT_DARK);
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfPassword = UIUtils.creerPasswordField(20);
        tfPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        if (prefillEmail != null && prefillEmail.equals("hanane.bensalm@email.com")) {
            tfPassword.setText("password123");
        } else {
            tfPassword.setText("");
        }

        // Message retour / erreur
        lblMessage = new JLabel(" ");
        lblMessage.setFont(UIUtils.FONT_SMALL);
        lblMessage.setForeground(UIUtils.COLOR_DANGER);
        lblMessage.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bouton Se Connecter
        JButton btnLogin = UIUtils.creerBouton("Se connecter", UIUtils.COLOR_PRIMARY, UIUtils.COLOR_WHITE);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> tenterConnexion());

        // Bouton Ouvrir un compte (Bien visible et stylisé)
        JButton btnRegister = UIUtils.creerBouton("+ Créer un Nouveau Compte TrustPay", new Color(241, 245, 249), UIUtils.COLOR_PRIMARY);
        btnRegister.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnRegister.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegister.addActionListener(e -> BanqueClientApp.afficherVueInscription());

        // Touche Entrée
        tfPassword.addActionListener(e -> tenterConnexion());
        tfEmail.addActionListener(e -> tfPassword.requestFocusInWindow());

        // Assemblage
        card.add(lblLogo);
        card.add(Box.createVerticalStrut(3));
        card.add(lblTag);
        card.add(Box.createVerticalStrut(15));
        card.add(lblInstruction);
        card.add(Box.createVerticalStrut(22));

        card.add(lblEmail);
        card.add(Box.createVerticalStrut(6));
        card.add(tfEmail);
        card.add(Box.createVerticalStrut(14));

        card.add(lblPassword);
        card.add(Box.createVerticalStrut(6));
        card.add(tfPassword);
        card.add(Box.createVerticalStrut(10));

        card.add(lblMessage);
        card.add(Box.createVerticalStrut(12));

        card.add(btnLogin);
        card.add(Box.createVerticalStrut(10));
        card.add(btnRegister);

        add(card);
    }

    private void tenterConnexion() {
        String email = tfEmail.getText().trim();
        String pass = new String(tfPassword.getPassword());

        if (email.isEmpty() || pass.isEmpty()) {
            lblMessage.setText("Veuillez renseigner votre email et mot de passe.");
            return;
        }

        BanqueRemote service = BanqueClientApp.getServiceBancaire();
        if (service == null) {
            boolean reconnecte = BanqueClientApp.initConnectionRMI();
            if (!reconnecte) {
                lblMessage.setText("Serveur TrustPay RMI injoignable (port 1099).");
                return;
            }
            service = BanqueClientApp.getServiceBancaire();
        }

        try {
            lblMessage.setForeground(UIUtils.COLOR_TEXT_MUTED);
            lblMessage.setText("Authentification sécurisée en cours...");

            Client client = service.authentifier(email, pass);
            if (client != null) {
                Compte compte = service.getCompteClient(client.getIdClient());
                if (compte != null) {
                    BanqueClientApp.afficherDashboard(client, compte);
                } else {
                    lblMessage.setForeground(UIUtils.COLOR_DANGER);
                    lblMessage.setText("Aucun compte actif associé à ce profil.");
                }
            } else {
                lblMessage.setForeground(UIUtils.COLOR_DANGER);
                lblMessage.setText("Identifiants incorrects. Veuillez réessayer.");
            }
        } catch (Exception e) {
            lblMessage.setForeground(UIUtils.COLOR_DANGER);
            lblMessage.setText("Erreur réseau : " + e.getMessage());
        }
    }
}
