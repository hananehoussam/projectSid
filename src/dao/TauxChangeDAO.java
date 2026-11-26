package dao;

import database.DatabaseConnection;
import model.TauxChange;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la table 'taux_change'.
 */
public class TauxChangeDAO {

    /**
     * Récupère tous les taux de change configurés en base de données.
     */
    public List<TauxChange> getTousLesTaux() throws SQLException {
        List<TauxChange> liste = new ArrayList<>();
        String sql = "SELECT * FROM taux_change ORDER BY devise_source, devise_cible";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                liste.add(new TauxChange(
                        rs.getInt("id_taux"),
                        rs.getString("devise_source"),
                        rs.getString("devise_cible"),
                        rs.getDouble("taux"),
                        rs.getTimestamp("date_mise_a_jour")
                ));
            }
        }
        return liste;
    }

    /**
     * Récupère le taux spécifique d'une paire de devises.
     */
    public double getTaux(String deviseSource, String deviseCible) throws SQLException {
        String sql = "SELECT taux FROM taux_change WHERE devise_source = ? AND devise_cible = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, deviseSource);
            pstmt.setString(2, deviseCible);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("taux");
                }
            }
        }
        // Valeurs de secours si la base ne contient pas encore la ligne
        if ("EUR".equalsIgnoreCase(deviseSource) && "DZD".equalsIgnoreCase(deviseCible)) return 146.50;
        if ("USD".equalsIgnoreCase(deviseSource) && "DZD".equalsIgnoreCase(deviseCible)) return 134.80;
        if ("DZD".equalsIgnoreCase(deviseSource) && "EUR".equalsIgnoreCase(deviseCible)) return 1.0 / 146.50;
        if ("DZD".equalsIgnoreCase(deviseSource) && "USD".equalsIgnoreCase(deviseCible)) return 1.0 / 134.80;
        if ("EUR".equalsIgnoreCase(deviseSource) && "USD".equalsIgnoreCase(deviseCible)) return 146.50 / 134.80;
        if ("USD".equalsIgnoreCase(deviseSource) && "EUR".equalsIgnoreCase(deviseCible)) return 134.80 / 146.50;
        return 1.0;
    }
}
