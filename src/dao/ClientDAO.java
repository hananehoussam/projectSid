package dao;

import database.DatabaseConnection;
import database.PasswordUtil;
import model.Client;

import java.sql.*;

/**
 * Data Access Object pour la table 'clients'.
 * Gère les opérations CRUD avec PreparedStatement pour contrer les injections SQL.
 */
public class ClientDAO {

    /**
     * Insère un nouveau client avec hachage de son mot de passe.
     * @return L'identifiant généré ou -1 en cas d'échec
     */
    public int creerClient(Client client) throws SQLException {
        String sql = "INSERT INTO clients (nom, prenom, age, salaire, email, mot_de_passe) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, client.getNom());
            pstmt.setString(2, client.getPrenom());
            pstmt.setInt(3, client.getAge());
            pstmt.setDouble(4, client.getSalaire());
            pstmt.setString(5, client.getEmail());
            // Sécurité : Stockage du hash SHA-256 et non du mot de passe en clair
            pstmt.setString(6, PasswordUtil.hacherMotDePasse(client.getMotDePasse()));

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int idGenere = generatedKeys.getInt(1);
                        client.setIdClient(idGenere);
                        return idGenere;
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Recherche un client par son adresse email (insensible à la casse).
     */
    public Client trouverParEmail(String email) throws SQLException {
        if (email == null) return null;
        String sql = "SELECT * FROM clients WHERE LOWER(email) = LOWER(?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapperClient(rs);
                }
            }
        }
        return null;
    }

    /**
     * Recherche un client par son identifiant unique.
     */
    public Client trouverParId(int idClient) throws SQLException {
        String sql = "SELECT * FROM clients WHERE id_client = ?";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idClient);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapperClient(rs);
                }
            }
        }
        return null;
    }

    /**
     * Vérifie si un email est déjà enregistré dans la base (insensible à la casse).
     */
    public boolean emailExiste(String email) throws SQLException {
        if (email == null) return false;
        String sql = "SELECT COUNT(*) FROM clients WHERE LOWER(email) = LOWER(?)";
        Connection conn = DatabaseConnection.getConnection();

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, email.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Transforme un enregistrement ResultSet en objet Client.
     */
    private Client mapperClient(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("id_client"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getInt("age"),
                rs.getDouble("salaire"),
                rs.getString("email"),
                rs.getString("mot_de_passe"),
                rs.getTimestamp("date_creation")
        );
    }
}
