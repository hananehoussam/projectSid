package dao;

import database.DatabaseConnection;
import model.Credit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la table 'credits'.
 */
public class CreditDAO {

    /**
     * Enregistre un dossier de demande de crédit.
     */
    public int enregistrerCredit(Credit credit) throws SQLException {
        String sql = "INSERT INTO credits (id_client, montant_demande, duree_mois, mensualite, taux_interet, statut, motif) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, credit.getIdClient());
            pstmt.setDouble(2, credit.getMontantDemande());
            pstmt.setInt(3, credit.getDureeMois());
            pstmt.setDouble(4, credit.getMensualite());
            pstmt.setDouble(5, credit.getTauxInteret());
            pstmt.setString(6, credit.getStatut());
            pstmt.setString(7, credit.getMotif());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int id = generatedKeys.getInt(1);
                        credit.setIdCredit(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Récupère la liste des demandes de crédits associées à un client.
     */
    public List<Credit> getCreditsParClient(int idClient) throws SQLException {
        List<Credit> liste = new ArrayList<>();
        String sql = "SELECT * FROM credits WHERE id_client = ? ORDER BY date_demande DESC";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idClient);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Credit(
                            rs.getInt("id_credit"),
                            rs.getInt("id_client"),
                            rs.getDouble("montant_demande"),
                            rs.getInt("duree_mois"),
                            rs.getDouble("mensualite"),
                            rs.getDouble("taux_interet"),
                            rs.getString("statut"),
                            rs.getString("motif"),
                            rs.getTimestamp("date_demande")
                    ));
                }
            }
        }
        return liste;
    }
}
