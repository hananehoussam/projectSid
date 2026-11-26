package database;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utilitaire de sécurité pour le hachage des mots de passe.
 * Utilise l'algorithme standard SHA-256 (standard Java sans bibliothèque externe).
 */
public class PasswordUtil {

    /**
     * Hache un mot de passe en clair avec SHA-256.
     * @param motDePasseEnClair Le mot de passe saisi par l'utilisateur
     * @return La chaîne hexadécimale de 64 caractères du hash
     */
    public static String hacherMotDePasse(String motDePasseEnClair) {
        if (motDePasseEnClair == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(motDePasseEnClair.getBytes(StandardCharsets.UTF_8));
            
            // Conversion du tableau de bytes en chaîne hexadécimale
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur critique : Algorithme SHA-256 indisponible", e);
        }
    }

    /**
     * Vérifie la concordance entre un mot de passe saisi et le hash stocké en base.
     */
    public static boolean verifierMotDePasse(String motDePasseEnClair, String hashStocke) {
        if (motDePasseEnClair == null || hashStocke == null) {
            return false;
        }
        String hashCalcule = hacherMotDePasse(motDePasseEnClair);
        return hashCalcule.equalsIgnoreCase(hashStocke);
    }
}
