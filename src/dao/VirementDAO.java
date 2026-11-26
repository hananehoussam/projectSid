package dao;

import database.DatabaseConnection;
import model.Virement;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la table 'virements'.
 */
public class VirementDAO {

    /**
     * Enregistre un virement bancaire dans la base de données.
     */
    public int enregistrerVirement(Virement v, Connection conn) throws SQLException {
        String sql = "INSERT INTO virements (id_compte_expediteur, id_compte_destinataire, montant, statut, motif) " +
                     "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, v.getIdCompteExpediteur());
            pstmt.setInt(2, v.getIdCompteDestinataire());
            pstmt.setDouble(3, v.getMontant());
            pstmt.setString(4, v.getStatut());
            pstmt.setString(5, v.getMotif());

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int id = keys.getInt(1);
                        v.setIdVirement(id);
                        return id;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Récupère la liste des virements reçus par un compte.
     * Effectue des jointures pour afficher le nom et le numéro de compte de l'expéditeur.
     */
    public List<Virement> getVirementsRecus(int idCompteDestinataire) throws SQLException {
        List<Virement> liste = new ArrayList<>();
        String sql = "SELECT v.*, " +
                     "ce.numero_compte AS num_exp, cd.numero_compte AS num_dest, " +
                     "(cle.prenom || ' ' || cle.nom) AS nom_exp, " +
                     "(cld.prenom || ' ' || cld.nom) AS nom_dest " +
                     "FROM virements v " +
                     "JOIN comptes ce ON v.id_compte_expediteur = ce.id_compte " +
                     "JOIN comptes cd ON v.id_compte_destinataire = cd.id_compte " +
                     "JOIN clients cle ON ce.id_client = cle.id_client " +
                     "JOIN clients cld ON cd.id_client = cld.id_client " +
                     "WHERE v.id_compte_destinataire = ? " +
                     "ORDER BY v.date_virement DESC";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCompteDestinataire);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Virement(
                            rs.getInt("id_virement"),
                            rs.getInt("id_compte_expediteur"),
                            rs.getInt("id_compte_destinataire"),
                            rs.getString("num_exp"),
                            rs.getString("num_dest"),
                            rs.getString("nom_exp"),
                            rs.getString("nom_dest"),
                            rs.getDouble("montant"),
                            rs.getString("statut"),
                            rs.getString("motif"),
                            rs.getTimestamp("date_virement")
                    ));
                }
            }
        }
        return liste;
    }

    /**
     * Récupère la liste des virements émis (envoyés) par un compte.
     */
    public List<Virement> getVirementsEnvoyes(int idCompteExpediteur) throws SQLException {
        List<Virement> liste = new ArrayList<>();
        String sql = "SELECT v.*, " +
                     "ce.numero_compte AS num_exp, cd.numero_compte AS num_dest, " +
                     "(cle.prenom || ' ' || cle.nom) AS nom_exp, " +
                     "(cld.prenom || ' ' || cld.nom) AS nom_dest " +
                     "FROM virements v " +
                     "JOIN comptes ce ON v.id_compte_expediteur = ce.id_compte " +
                     "JOIN comptes cd ON v.id_compte_destinataire = cd.id_compte " +
                     "JOIN clients cle ON ce.id_client = cle.id_client " +
                     "JOIN clients cld ON cd.id_client = cld.id_client " +
                     "WHERE v.id_compte_expediteur = ? " +
                     "ORDER BY v.date_virement DESC";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCompteExpediteur);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Virement(
                            rs.getInt("id_virement"),
                            rs.getInt("id_compte_expediteur"),
                            rs.getInt("id_compte_destinataire"),
                            rs.getString("num_exp"),
                            rs.getString("num_dest"),
                            rs.getString("nom_exp"),
                            rs.getString("nom_dest"),
                            rs.getDouble("montant"),
                            rs.getString("statut"),
                            rs.getString("motif"),
                            rs.getTimestamp("date_virement")
                    ));
                }
            }
        }
        return liste;
    }
}
