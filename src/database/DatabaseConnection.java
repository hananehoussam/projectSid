package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestionnaire de connexion à la base de données locale SQLite (TrustPay).
 * Initialise automatiquement les tables et les comptes de test au format RIP BaridiMob.
 */
public class DatabaseConnection {

    private static final String DB_FILE = "banque.db";
    private static final String URL = "jdbc:sqlite:" + DB_FILE;

    private static Connection connection = null;

    private DatabaseConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(URL);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("[ERREUR] Driver SQLite introuvable dans lib/ : " + e.getMessage());
            throw new SQLException("Driver SQLite introuvable", e);
        }
        return connection;
    }

    /**
     * Initialise automatiquement la base de données avec le schéma complet TrustPay
     * et les comptes RIP BaridiMob.
     */
    public static synchronized void initialiserBaseDeDonnees() {
        try {
            Connection conn = getConnection();
            try (Statement stmt = conn.createStatement()) {

                // 1. Table clients
                stmt.execute("CREATE TABLE IF NOT EXISTS clients (" +
                        "id_client INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "nom TEXT NOT NULL, " +
                        "prenom TEXT NOT NULL, " +
                        "age INTEGER NOT NULL, " +
                        "salaire REAL NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "mot_de_passe TEXT NOT NULL, " +
                        "date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP);");

                // 2. Table comptes (avec numéro_compte stockant le RIP 20 chiffres BaridiMob)
                stmt.execute("CREATE TABLE IF NOT EXISTS comptes (" +
                        "id_compte INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "numero_compte TEXT NOT NULL UNIQUE, " +
                        "solde REAL NOT NULL DEFAULT 0.0, " +
                        "type_compte TEXT DEFAULT 'COURANT', " +
                        "id_client INTEGER NOT NULL, " +
                        "date_ouverture TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (id_client) REFERENCES clients(id_client) ON DELETE CASCADE);");

                // 3. Table transactions
                stmt.execute("CREATE TABLE IF NOT EXISTS transactions (" +
                        "id_transaction INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "id_compte INTEGER NOT NULL, " +
                        "type_operation TEXT NOT NULL, " +
                        "montant REAL NOT NULL, " +
                        "solde_apres REAL NOT NULL, " +
                        "description TEXT, " +
                        "date_transaction TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (id_compte) REFERENCES comptes(id_compte) ON DELETE CASCADE);");

                // 4. Table virements
                stmt.execute("CREATE TABLE IF NOT EXISTS virements (" +
                        "id_virement INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "id_compte_expediteur INTEGER NOT NULL, " +
                        "id_compte_destinataire INTEGER NOT NULL, " +
                        "montant REAL NOT NULL, " +
                        "statut TEXT NOT NULL, " +
                        "motif TEXT, " +
                        "date_virement TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (id_compte_expediteur) REFERENCES comptes(id_compte), " +
                        "FOREIGN KEY (id_compte_destinataire) REFERENCES comptes(id_compte));");

                // 5. Table credits
                stmt.execute("CREATE TABLE IF NOT EXISTS credits (" +
                        "id_credit INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "id_client INTEGER NOT NULL, " +
                        "montant_demande REAL NOT NULL, " +
                        "duree_mois INTEGER NOT NULL, " +
                        "mensualite REAL NOT NULL, " +
                        "taux_interet REAL NOT NULL, " +
                        "statut TEXT NOT NULL, " +
                        "motif TEXT, " +
                        "date_demande TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "FOREIGN KEY (id_client) REFERENCES clients(id_client) ON DELETE CASCADE);");

                // 6. Table taux_change
                stmt.execute("CREATE TABLE IF NOT EXISTS taux_change (" +
                        "id_taux INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "devise_source TEXT NOT NULL, " +
                        "devise_cible TEXT NOT NULL, " +
                        "taux REAL NOT NULL, " +
                        "date_mise_a_jour TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "UNIQUE (devise_source, devise_cible));");

                // Insérer les taux de change par défaut si vide
                ResultSet rsTaux = stmt.executeQuery("SELECT COUNT(*) FROM taux_change;");
                if (rsTaux.next() && rsTaux.getInt(1) == 0) {
                    stmt.execute("INSERT INTO taux_change (devise_source, devise_cible, taux) VALUES " +
                            "('EUR', 'DZD', 146.50), " +
                            "('USD', 'DZD', 134.80), " +
                            "('DZD', 'EUR', 0.00682), " +
                            "('DZD', 'USD', 0.00741), " +
                            "('EUR', 'USD', 1.0868), " +
                            "('USD', 'EUR', 0.9201);");
                }

                // Insérer le compte de test pour BENSALM HANANE (Âge = 22)
                String checkClient = "SELECT COUNT(*) FROM clients WHERE email = 'hanane.bensalm@email.com';";
                ResultSet rsClient = stmt.executeQuery(checkClient);
                if (rsClient.next() && rsClient.getInt(1) == 0) {
                    String hashPass = PasswordUtil.hacherMotDePasse("password123");

                    String sqlClient = "INSERT INTO clients (nom, prenom, age, salaire, email, mot_de_passe) " +
                            "VALUES ('Bensalm', 'Hanane', 22, 75000.0, 'hanane.bensalm@email.com', ?);";
                    try (PreparedStatement pstmt = conn.prepareStatement(sqlClient)) {
                        pstmt.setString(1, hashPass);
                        pstmt.executeUpdate();
                    }

                    ResultSet rsId = stmt.executeQuery("SELECT id_client FROM clients WHERE email = 'hanane.bensalm@email.com';");
                    if (rsId.next()) {
                        int idClient = rsId.getInt("id_client");

                        // Créer le compte bancaire de Hanane avec un RIP BaridiMob 20 chiffres
                        // Format Algérien standard : 007 99999 0020240001 85
                        String ripHanane = "00799999002024000185";
                        stmt.execute("INSERT INTO comptes (numero_compte, solde, type_compte, id_client) " +
                                "VALUES ('" + ripHanane + "', 150000.0, 'COURANT', " + idClient + ");");

                        ResultSet rsCompte = stmt.executeQuery("SELECT id_compte FROM comptes WHERE numero_compte = '" + ripHanane + "';");
                        if (rsCompte.next()) {
                            int idCompte = rsCompte.getInt("id_compte");

                            stmt.execute("INSERT INTO transactions (id_compte, type_operation, montant, solde_apres, description) VALUES " +
                                    "(" + idCompte + ", 'DEPOT', 100000.0, 100000.0, 'Versement initial ouverture compte'), " +
                                    "(" + idCompte + ", 'DEPOT', 60000.0, 160000.0, 'Virement de salaire mensuel'), " +
                                    "(" + idCompte + ", 'RETRAIT', 10000.0, 150000.0, 'Retrait distributeur automatique GAB');");

                            stmt.execute("INSERT INTO credits (id_client, montant_demande, duree_mois, mensualite, taux_interet, statut, motif) VALUES " +
                                    "(" + idClient + ", 200000.0, 24, 9166.67, 5.0, 'ACCORDE', 'Dossier approuvé : Mensualité inférieure à 30% du salaire');");
                        }
                    }
                    System.out.println("[TRUSTPAY] Compte de démonstration créé : Bensalm Hanane (Âge: 22 ans, RIP: 00799999002024000185).");
                }

                // Insérer le compte de test pour KADDOUR SARAH (Destinataire pour tester les virements RIP)
                String checkClientB = "SELECT COUNT(*) FROM clients WHERE email = 'sarah.kaddour@email.com';";
                ResultSet rsClientB = stmt.executeQuery(checkClientB);
                if (rsClientB.next() && rsClientB.getInt(1) == 0) {
                    String hashPassB = PasswordUtil.hacherMotDePasse("password123");
                    String sqlClientB = "INSERT INTO clients (nom, prenom, age, salaire, email, mot_de_passe) " +
                            "VALUES ('Kaddour', 'Sarah', 28, 95000.0, 'sarah.kaddour@email.com', ?);";
                    try (PreparedStatement pstmtB = conn.prepareStatement(sqlClientB)) {
                        pstmtB.setString(1, hashPassB);
                        pstmtB.executeUpdate();
                    }

                    ResultSet rsIdB = stmt.executeQuery("SELECT id_client FROM clients WHERE email = 'sarah.kaddour@email.com';");
                    if (rsIdB.next()) {
                        int idClientB = rsIdB.getInt("id_client");
                        String ripSarah = "00799999002024000292";
                        stmt.execute("INSERT INTO comptes (numero_compte, solde, type_compte, id_client) " +
                                "VALUES ('" + ripSarah + "', 50000.0, 'COURANT', " + idClientB + ");");
                    }
                    System.out.println("[TRUSTPAY] Compte destinataire créé : Kaddour Sarah (RIP: 00799999002024000292).");
                }
            }
            System.out.println("[TRUSTPAY] Base de données 'banque.db' initialisée avec succès.");
        } catch (SQLException e) {
            System.err.println("[ERREUR SQLITE] Échec de l'initialisation : " + e.getMessage());
        }
    }

    public static synchronized void fermerConnexion() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) connection.close();
            } catch (SQLException ignored) {
            } finally {
                connection = null;
            }
        }
    }
}
