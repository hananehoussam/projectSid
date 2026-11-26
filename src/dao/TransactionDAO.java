package dao;

import database.DatabaseConnection;
import model.Transaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la table 'transactions'.
 */
public class TransactionDAO {

    /**
     * Enregistre une nouvelle transaction (Dépôt ou Retrait).
     */
    public int enregistrerTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (id_compte, type_operation, montant, solde_apres, description) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, transaction.getIdCompte());
            pstmt.setString(2, transaction.getTypeOperation());
            pstmt.setDouble(3, transaction.getMontant());
            pstmt.setDouble(4, transaction.getSoldeApres());
            pstmt.setString(5, transaction.getDescription());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        transaction.setIdTransaction(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Récupère l'historique complet des transactions d'un compte, trié par date décroissante.
     */
    public List<Transaction> getHistoriqueParCompte(int idCompte) throws SQLException {
        return getHistoriqueParCompteEtFiltre(idCompte, "TOUS");
    }

    /**
     * Récupère l'historique filtré par type (DEPOT, RETRAIT, VIREMENT_ENVOYE, VIREMENT_RECU, ou TOUS).
     */
    public List<Transaction> getHistoriqueParCompteEtFiltre(int idCompte, String filtre) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        boolean hasFilter = filtre != null && !filtre.equalsIgnoreCase("TOUS") && !filtre.trim().isEmpty();
        
        String sql = hasFilter 
                ? "SELECT * FROM transactions WHERE id_compte = ? AND type_operation = ? ORDER BY date_transaction DESC"
                : "SELECT * FROM transactions WHERE id_compte = ? ORDER BY date_transaction DESC";
        
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCompte);
            if (hasFilter) {
                pstmt.setString(2, filtre.trim());
            }
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(new Transaction(
                            rs.getInt("id_transaction"),
                            rs.getInt("id_compte"),
                            rs.getString("type_operation"),
                            rs.getDouble("montant"),
                            rs.getDouble("solde_apres"),
                            rs.getString("description"),
                            rs.getTimestamp("date_transaction")
                    ));
                }
            }
        }
        return transactions;
    }
}
