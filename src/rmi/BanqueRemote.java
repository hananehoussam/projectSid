package rmi;

import model.Client;
import model.Compte;
import model.Credit;
import model.TauxChange;
import model.Transaction;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface distante Java RMI pour le Système Informatique Bancaire (SID).
 * Déclare toutes les opérations accessibles aux clients distants.
 */
public interface BanqueRemote extends Remote {

    /**
     * Authentifie un client par son email et son mot de passe.
     * @return L'objet Client si succès, ou null si échec
     */
    Client authentifier(String email, String motDePasse) throws RemoteException, Exception;

    /**
     * Crée un nouveau compte client et génère un compte bancaire avec numéro unique.
     * @return Le compte nouvellement créé
     */
    Compte creerCompteEtClient(String nom, String prenom, int age, double salaire, String email, String motDePasse) throws RemoteException, Exception;

    /**
     * Récupère le compte bancaire associé à un client.
     */
    Compte getCompteClient(int idClient) throws RemoteException, Exception;

    /**
     * Récupère les informations à jour d'un client.
     */
    Client getClientInfo(int idClient) throws RemoteException, Exception;

    /**
     * Effectue un dépôt d'argent sur le compte (Crédit du compte).
     * Thread-safe et transactionnel.
     */
    boolean effectuerDepot(int idCompte, double montant, String description) throws RemoteException, Exception;

    /**
     * Effectue un retrait d'argent sur le compte (Débit du compte).
     * Empêche impérativement tout retrait supérieur au solde disponible.
     * Thread-safe et transactionnel.
     */
    boolean effectuerRetrait(int idCompte, double montant, String description) throws RemoteException, Exception;

    /**
     * Effectue un virement bancaire atomique entre deux comptes.
     * Débite l'expéditeur, crédite le destinataire et enregistre les mouvements.
     */
    boolean effectuerVirement(int idCompteExpediteur, String numeroCompteDestinataire, double montant, String motif) throws RemoteException, Exception;

    /**
     * Récupère la liste des virements reçus par un compte (avec nom de l'expéditeur).
     */
    List<model.Virement> getVirementsRecus(int idCompte) throws RemoteException, Exception;

    /**
     * Récupère la liste des virements émis (envoyés) par un compte.
     */
    List<model.Virement> getVirementsEnvoyes(int idCompte) throws RemoteException, Exception;

    /**
     * Récupère l'historique complet des transactions d'un compte.
     */
    List<Transaction> getHistoriqueTransactions(int idCompte) throws RemoteException, Exception;

    /**
     * Récupère l'historique des transactions filtré par type (DEPOT, RETRAIT, VIREMENT_ENVOYE, VIREMENT_RECU, TOUS).
     */
    List<Transaction> getHistoriqueTransactionsFiltre(int idCompte, String filtre) throws RemoteException, Exception;

    /**
     * Récupère l'ensemble des taux de change disponibles en base de données.
     */
    List<TauxChange> getTousLesTauxChange() throws RemoteException, Exception;

    /**
     * Calcule la conversion d'un montant entre deux devises.
     */
    double convertirDevise(double montant, String deviseSource, String deviseCible) throws RemoteException, Exception;

    /**
     * Évalue et enregistre une demande de crédit bancaire.
     * Respecte la contrainte : mensualité <= 30% du salaire mensuel.
     */
    ResultatCredit simulerEtDemanderCredit(int idClient, int age, double salaire, double montantDemande) throws RemoteException, Exception;

    /**
     * Récupère l'historique des crédits d'un client.
     */
    List<Credit> getHistoriqueCredits(int idClient) throws RemoteException, Exception;
}
