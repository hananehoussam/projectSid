package server;

import database.DatabaseConnection;
import rmi.BanqueRemote;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import java.sql.Connection;

/**
 * Lanceur du Serveur RMI pour le Système Informatique Bancaire.
 * Initialise le registre RMI sur le port 1099 et publie le service bancaire.
 */
public class BanqueServer {

    public static final int RMI_PORT = 1099;
    public static final String SERVICE_NAME = "BanqueService";

    public static void main(String[] args) {
        System.out.println("=============================================================");
        System.out.println("   TRUSTPAY – SYSTÈME BANCAIRE & RIP BARIDIMOB (SERVEUR RMI) ");
        System.out.println("=============================================================");

        // 1. Initialisation de la base de données SQLite (création automatique des tables et données de test)
        try {
            System.out.println("[SERVEUR] Initialisation de la base SQLite 'banque.db'...");
            DatabaseConnection.initialiserBaseDeDonnees();
            System.out.println("[SERVEUR] [OK] Base de données prête.");
        } catch (Exception e) {
            System.err.println("[AVERTISSEMENT] Erreur initialisation SQLite : " + e.getMessage());
        }

        // 2. Initialisation du registre RMI et enregistrement du service distant
        try {
            System.out.println("[SERVEUR] Démarrage du registre RMI sur le port " + RMI_PORT + "...");
            try {
                LocateRegistry.createRegistry(RMI_PORT);
                System.out.println("[SERVEUR] [OK] Registre RMI créé sur le port " + RMI_PORT);
            } catch (Exception e) {
                // Si le registre tourne déjà (ex: rmiregistry lancé manuellement), on continue
                System.out.println("[SERVEUR] [INFO] Le registre RMI existe déjà sur le port " + RMI_PORT);
            }

            // 3. Instanciation du service distant
            BanqueRemote serviceBancaire = new BanqueRemoteImpl();

            // 4. Publication de l'objet distant dans l'annuaire RMI
            String url = "rmi://localhost:" + RMI_PORT + "/" + SERVICE_NAME;
            Naming.rebind(url, serviceBancaire);

            System.out.println("[SERVEUR] [OK] Service bancaire publié sous l'URL : " + url);
            System.out.println("[SERVEUR] En attente des requêtes des clients Swing...");
            System.out.println("=============================================================");

        } catch (Exception e) {
            System.err.println("[SERVEUR] [ERREUR CRITIQUE] Impossible d'initialiser RMI : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
