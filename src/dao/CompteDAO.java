package dao;

import database.DatabaseConnection;
import model.Compte;

import java.sql.*;
import java.util.Random;

/**
 * Data Access Object pour la table 'comptes'.
 */
public class CompteDAO {

    /**
     * Crée un nouveau compte bancaire associé à un client.
     */
    public int creerCompte(Compte compte) throws SQLException {
        String sql = "INSERT INTO comptes (numero_compte, solde, type_compte, id_client) VALUES (?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, compte.getNumeroCompte());
            pstmt.setDouble(2, compte.getSolde());
            pstmt.setString(3, compte.getTypeCompte());
            pstmt.setInt(4, compte.getIdClient());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int idGenere = generatedKeys.getInt(1);
                        compte.setIdCompte(idGenere);
                        return idGenere;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Récupère le compte bancaire d'un client donné.
     */
    public Compte trouverParClientId(int idClient) throws SQLException {
        String sql = "SELECT * FROM comptes WHERE id_client = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idClient);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapperCompte(rs);
                }
            }
        }
        return null;
    }

    /**
     * Récupère un compte par son identifiant unique.
     */
    public Compte trouverParId(int idCompte) throws SQLException {
        String sql = "SELECT * FROM comptes WHERE id_compte = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCompte);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapperCompte(rs);
                }
            }
        }
        return null;
    }

    /**
     * Récupère un compte par son numéro de compte / RIP BaridiMob (20 chiffres).
     * Ignore les espaces et les tirets pour faciliter la saisie de l'utilisateur.
     */
    public Compte trouverParNumero(String numeroCompte) throws SQLException {
        if (numeroCompte == null) return null;
        String cleanNumero = numeroCompte.replaceAll("[\\s-]+", "").trim();

        String sql = "SELECT * FROM comptes WHERE REPLACE(REPLACE(numero_compte, ' ', ''), '-', '') = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cleanNumero);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapperCompte(rs);
                }
            }
        }
        return null;
    }

    /**
     * Met à jour le solde d'un compte (utilisé lors des dépôts et retraits).
     */
    public boolean mettreAJourSolde(int idCompte, double nouveauSolde) throws SQLException {
        String sql = "UPDATE comptes SET solde = ? WHERE id_compte = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, nouveauSolde);
            pstmt.setInt(2, idCompte);
            return pstmt.executeUpdate() > 0;
        }
    }

    /**
     * Génère un numéro de compte unique au format standard RIP BaridiMob algérien (20 chiffres).
     * Format : 00799999 + 10 chiffres de compte + 2 chiffres de clé.
     * Exemple : 007999998472910342
     */
    public String genererNumeroCompteUnique() throws SQLException {
        Random random = new Random();
        String rip;
        boolean existe;
        do {
            long comptePart = 1000000000L + (long)(random.nextDouble() * 8999999999L);
            int clePart = 10 + random.nextInt(89);
            rip = "00799999" + comptePart + clePart;
            existe = (trouverParNumero(rip) != null);
        } while (existe);
        return rip;
    }

    private Compte mapperCompte(ResultSet rs) throws SQLException {
        return new Compte(
                rs.getInt("id_compte"),
                rs.getString("numero_compte"),
                rs.getDouble("solde"),
                rs.getString("type_compte"),
                rs.getInt("id_client"),
                rs.getTimestamp("date_ouverture")
        );
    }
}
