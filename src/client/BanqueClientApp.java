package client;

import model.Client;
import model.Compte;
import rmi.BanqueRemote;

import javax.swing.*;
import java.awt.*;
import java.rmi.Naming;

/**
 * Point d'entrée principal de l'application Client Java Swing.
 * Établit la connexion RMI avec le serveur et orchestre les fenêtres.
 */
public class BanqueClientApp {

    private static BanqueRemote serviceBancaire;
    private static JFrame mainFrame;

    // État de la session courante
    private static Client clientConnecte = null;
    private static Compte compteClient = null;

    public static void main(String[] args) {
        // Activation du lissage des polices (Antialiasing moderne)
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            initConnectionRMI();
            creerFenetrePrincipale();
            afficherVueConnexion();
        });
    }

    /**
     * Établit la liaison RMI vers le serveur distant (lookup).
     */
    public static boolean initConnectionRMI() {
        try {
            String url = "rmi://localhost:1099/BanqueService";
            serviceBancaire = (BanqueRemote) Naming.lookup(url);
            System.out.println("[TRUSTPAY CLIENT] Connexion réussie au serveur distant : " + url);
            return true;
        } catch (Exception e) {
            System.err.println("[TRUSTPAY CLIENT] Impossible de joindre le serveur RMI : " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Impossible de joindre le serveur TrustPay RMI.\n" +
                    "Assurez-vous que 'BanqueServer' est bien lancé sur le port 1099.\n\n" +
                    "Erreur : " + e.getMessage(),
                    "Erreur de connexion Serveur",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private static void creerFenetrePrincipale() {
        mainFrame = new JFrame("TrustPay – Plateforme Bancaire & Financière");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(1150, 740);
        mainFrame.setMinimumSize(new Dimension(1000, 650));
        mainFrame.setLocationRelativeTo(null);
    }

    /**
     * Affiche la page de connexion avec l'email par défaut de Hanane.
     */
    public static void afficherVueConnexion() {
        afficherVueConnexion("hanane.bensalm@email.com");
    }

    /**
     * Affiche la page de connexion avec un email spécifique pré-rempli.
     */
    public static void afficherVueConnexion(String prefillEmail) {
        clientConnecte = null;
        compteClient = null;
        mainFrame.setTitle("TrustPay - Connexion Sécurisée");
        mainFrame.setContentPane(new LoginView(prefillEmail));
        mainFrame.revalidate();
        mainFrame.repaint();
        mainFrame.setVisible(true);
    }

    /**
     * Affiche la page d'inscription.
     */
    public static void afficherVueInscription() {
        mainFrame.setTitle("TrustPay - Inscription & Génération de RIP BaridiMob");
        mainFrame.setContentPane(new RegisterView());
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Affiche le tableau de bord principal après une authentification réussie.
     */
    public static void afficherDashboard(Client client, Compte compte) {
        clientConnecte = client;
        compteClient = compte;
        mainFrame.setTitle("TrustPay - Espace Bancaire (" + client.getNomComplet() + " • RIP BaridiMob)");
        mainFrame.setContentPane(new MainDashboardView(client, compte));
        mainFrame.revalidate();
        mainFrame.repaint();
    }

    /**
     * Rafraîchit les données du compte et du client depuis le serveur RMI,
     * et synchronise instantanément toutes les vues de l'application.
     */
    public static void rafraichirToutesLesVues() {
        rafraichirSession();
        if (mainFrame != null && mainFrame.getContentPane() instanceof MainDashboardView) {
            ((MainDashboardView) mainFrame.getContentPane()).rafraichirToutesLesVues();
        }
    }

    /**
     * Rafraîchit les données du compte et du client depuis le serveur RMI.
     */
    public static void rafraichirSession() {
        if (clientConnecte != null && serviceBancaire != null) {
            try {
                compteClient = serviceBancaire.getCompteClient(clientConnecte.getIdClient());
                clientConnecte = serviceBancaire.getClientInfo(clientConnecte.getIdClient());
            } catch (Exception e) {
                System.err.println("Erreur rafraîchissement session : " + e.getMessage());
            }
        }
    }

    // Getters
    public static BanqueRemote getServiceBancaire() {
        return serviceBancaire;
    }

    public static Client getClientConnecte() {
        return clientConnecte;
    }

    public static Compte getCompteClient() {
        return compteClient;
    }

    public static JFrame getMainFrame() {
        return mainFrame;
    }
}
