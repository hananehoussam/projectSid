package server;

import dao.ClientDAO;
import dao.CompteDAO;
import dao.CreditDAO;
import dao.TauxChangeDAO;
import dao.TransactionDAO;
import dao.VirementDAO;
import database.DatabaseConnection;
import database.PasswordUtil;
import model.*;
import rmi.BanqueRemote;
import rmi.ResultatCredit;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation du service RMI de la banque.
 * Hérite de UnicastRemoteObject pour gérer les appels distants.
 * Gère le multi-threading et la concurrence grâce aux blocs synchronisés
 * et aux transactions SQL atomiques (commit / rollback).
 */
public class BanqueRemoteImpl extends UnicastRemoteObject implements BanqueRemote {
    private static final long serialVersionUID = 1L;

    // Règles simples et modifiables de crédit bancaire
    public static final double SEUIL_SALAIRE_MIN = 30000.0; // DZD minimum pour prétendre à un crédit
    public static final int AGE_MINIMUM = 19;                // Ans minimum (majorité légale d'emprunt)
    public static final int AGE_MAXIMUM_FIN_CREDIT = 65;     // Ans maximum (âge de départ à la retraite)
    public static final double RATIO_MAX_SALAIRE = 0.30;     // Maximum 30% du salaire mensuel (anti-surendettement)
    public static final double TAUX_INTERET_ANNUEL = 5.0;    // 5% d'intérêt annuel simple
    public static final double PLAFOND_CREDIT_MAX = 5000000.0; // Plafond maximal de 5 000 000 DZD pour particulier

    private final ClientDAO clientDAO;
    private final CompteDAO compteDAO;
    private final TransactionDAO transactionDAO;
    private final CreditDAO creditDAO;
    private final TauxChangeDAO tauxChangeDAO;
    private final VirementDAO virementDAO;

    public BanqueRemoteImpl() throws RemoteException {
        super();
        this.clientDAO = new ClientDAO();
        this.compteDAO = new CompteDAO();
        this.transactionDAO = new TransactionDAO();
        this.creditDAO = new CreditDAO();
        this.tauxChangeDAO = new TauxChangeDAO();
        this.virementDAO = new VirementDAO();
    }

    private void logAction(String message) {
        String threadName = Thread.currentThread().getName();
        System.out.println("[SERVEUR RMI] [Thread: " + threadName + "] " + message);
    }

    @Override
    public Client authentifier(String email, String motDePasse) throws RemoteException, Exception {
        logAction("Tentative d'authentification pour : " + email);
        if (email == null || motDePasse == null || email.trim().isEmpty()) {
            return null;
        }

        Client client = clientDAO.trouverParEmail(email.trim());
        if (client != null) {
            // Vérification du mot de passe haché SHA-256
            if (PasswordUtil.verifierMotDePasse(motDePasse, client.getMotDePasse())) {
                logAction("Authentification réussie pour client ID: " + client.getIdClient());
                // Pour sécurité réseau, on ne renvoie pas le mot de passe vers le client
                client.setMotDePasse(null);
                return client;
            }
        }
        logAction("Échec de connexion pour : " + email);
        return null;
    }

    @Override
    public Compte creerCompteEtClient(String nom, String prenom, int age, double salaire, String email, String motDePasse) throws RemoteException, Exception {
        logAction("Création d'un nouveau compte pour : " + prenom + " " + nom + " (" + email + ")");

        // Validation des règles de gestion élémentaires
        if (nom == null || nom.trim().isEmpty() || prenom == null || prenom.trim().isEmpty()) {
            throw new Exception("Le nom et le prénom sont obligatoires.");
        }
        if (age < 18) {
            throw new Exception("L'âge légal minimum pour ouvrir un compte bancaire est de 18 ans.");
        }
        if (salaire < 0) {
            throw new Exception("Le salaire ne peut pas être négatif.");
        }
        if (email == null || !email.contains("@")) {
            throw new Exception("Veuillez fournir une adresse email valide.");
        }
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new Exception("Le mot de passe doit comporter au moins 4 caractères.");
        }

        Connection conn = DatabaseConnection.getConnection();
        boolean initialAutoCommit = conn.getAutoCommit();

        try {
            // Début d'une transaction SQL atomique pour garantir la cohérence client + compte
            conn.setAutoCommit(false);

            if (clientDAO.emailExiste(email.trim())) {
                throw new Exception("Cet email est déjà associé à un compte bancaire existant.");
            }

            // 1. Insertion du client
            Client nouveauClient = new Client(nom.trim(), prenom.trim(), age, salaire, email.trim(), motDePasse);
            int idClient = clientDAO.creerClient(nouveauClient);
            if (idClient <= 0) {
                throw new Exception("Échec de l'enregistrement des données client.");
            }

            // 2. Génération automatique du numéro de compte unique
            String numeroCompte = compteDAO.genererNumeroCompteUnique();

            // 3. Création du compte avec solde initial de 0.0 DZD
            Compte nouveauCompte = new Compte(numeroCompte, 0.0, "COURANT", idClient);
            int idCompte = compteDAO.creerCompte(nouveauCompte);
            if (idCompte <= 0) {
                throw new Exception("Échec de la création du compte bancaire.");
            }

            // Validation de la transaction
            conn.commit();
            logAction("Client #" + idClient + " et Compte N° " + numeroCompte + " créés avec succès.");

            return nouveauCompte;
        } catch (Exception ex) {
            conn.rollback();
            logAction("Erreur création compte, rollback effectué : " + ex.getMessage());
            throw ex;
        } finally {
            conn.setAutoCommit(initialAutoCommit);
        }
    }

    @Override
    public Compte getCompteClient(int idClient) throws RemoteException, Exception {
        logAction("Consultation du compte pour client ID: " + idClient);
        return compteDAO.trouverParClientId(idClient);
    }

    @Override
    public Client getClientInfo(int idClient) throws RemoteException, Exception {
        logAction("Consultation des informations du client ID: " + idClient);
        Client c = clientDAO.trouverParId(idClient);
        if (c != null) {
            c.setMotDePasse(null); // Sécurité
        }
        return c;
    }

    @Override
    public synchronized boolean effectuerDepot(int idCompte, double montant, String description) throws RemoteException, Exception {
        logAction("Demande de DÉPÔT de " + montant + " DZD sur le compte ID: " + idCompte);
        if (montant <= 0) {
            throw new Exception("Le montant du dépôt doit être strictement positif.");
        }

        Connection conn = DatabaseConnection.getConnection();
        boolean initialAutoCommit = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            // Récupération de l'état actuel du compte
            String sqlCheck = "SELECT solde FROM comptes WHERE id_compte = ?";
            double soldeActuel = 0.0;
            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sqlCheck)) {
                pstmt.setInt(1, idCompte);
                try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        soldeActuel = rs.getDouble("solde");
                    } else {
                        throw new Exception("Compte introuvable.");
                    }
                }
            }

            double nouveauSolde = soldeActuel + montant;

            // Mise à jour du solde
            compteDAO.mettreAJourSolde(idCompte, nouveauSolde);

            // Enregistrement dans l'historique des transactions
            String desc = (description != null && !description.trim().isEmpty()) ? description.trim() : "Dépôt d'argent";
            Transaction tx = new Transaction(idCompte, "DEPOT", montant, nouveauSolde, desc);
            transactionDAO.enregistrerTransaction(tx);

            conn.commit();
            logAction("Dépôt réussi. Ancien solde: " + soldeActuel + " -> Nouveau solde: " + nouveauSolde);
            return true;
        } catch (Exception e) {
            conn.rollback();
            logAction("Erreur lors du dépôt : " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(initialAutoCommit);
        }
    }

    @Override
    public synchronized boolean effectuerRetrait(int idCompte, double montant, String description) throws RemoteException, Exception {
        logAction("Demande de RETRAIT de " + montant + " DZD sur le compte ID: " + idCompte);
        if (montant <= 0) {
            throw new Exception("Le montant du retrait doit être strictement positif.");
        }

        Connection conn = DatabaseConnection.getConnection();
        boolean initialAutoCommit = conn.getAutoCommit();

        try {
            conn.setAutoCommit(false);

            // Vérification du solde du compte
            String sqlCheck = "SELECT solde FROM comptes WHERE id_compte = ?";
            double soldeActuel = 0.0;
            try (java.sql.PreparedStatement pstmt = conn.prepareStatement(sqlCheck)) {
                pstmt.setInt(1, idCompte);
                try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        soldeActuel = rs.getDouble("solde");
                    } else {
                        throw new Exception("Compte introuvable.");
                    }
                }
            }

            // RÈGLE IMPÉRATIVE : Empêcher un retrait supérieur au solde disponible
            if (montant > soldeActuel) {
                conn.rollback();
                logAction("Retrait refusé : Solde insuffisant (Solde dispo: " + soldeActuel + " DZD, Demandé: " + montant + " DZD)");
                throw new Exception("Opération impossible : Solde insuffisant ! (Solde actuel : " + String.format("%.2f", soldeActuel) + " DZD)");
            }

            double nouveauSolde = soldeActuel - montant;

            // Mise à jour du solde
            compteDAO.mettreAJourSolde(idCompte, nouveauSolde);

            // Enregistrement de la transaction
            String desc = (description != null && !description.trim().isEmpty()) ? description.trim() : "Retrait d'argent";
            Transaction tx = new Transaction(idCompte, "RETRAIT", montant, nouveauSolde, desc);
            transactionDAO.enregistrerTransaction(tx);

            conn.commit();
            logAction("Retrait validé avec succès. Nouveau solde: " + nouveauSolde);
            return true;
        } catch (Exception e) {
            conn.rollback();
            logAction("Erreur lors du retrait : " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(initialAutoCommit);
        }
    }

    @Override
    public synchronized boolean effectuerVirement(int idCompteExpediteur, String numeroCompteDestinataire, double montant, String motif) throws RemoteException, Exception {
        logAction("Demande de VIREMENT de " + montant + " DZD du compte #" + idCompteExpediteur + " vers " + numeroCompteDestinataire);

        if (montant <= 0) {
            throw new Exception("Le montant du virement doit être strictement positif.");
        }
        if (numeroCompteDestinataire == null || numeroCompteDestinataire.trim().isEmpty()) {
            throw new Exception("Veuillez renseigner le numéro du compte destinataire.");
        }

        Connection conn = DatabaseConnection.getConnection();
        boolean initialAutoCommit = conn.getAutoCommit();

        try {
            // Atomicité stricte de la transaction SQL (ACID)
            conn.setAutoCommit(false);

            // 1. Vérification de l'existence du compte destinataire
            Compte compteDest = compteDAO.trouverParNumero(numeroCompteDestinataire.trim());
            if (compteDest == null) {
                throw new Exception("Le compte destinataire '" + numeroCompteDestinataire.trim() + "' n'existe pas.");
            }

            if (compteDest.getIdCompte() == idCompteExpediteur) {
                throw new Exception("Opération impossible : vous ne pouvez pas effectuer un virement vers votre propre compte.");
            }

            // 2. Vérification du solde de l'expéditeur
            Compte compteExp = compteDAO.trouverParId(idCompteExpediteur);
            if (compteExp == null) {
                throw new Exception("Compte expéditeur introuvable.");
            }

            if (montant > compteExp.getSolde()) {
                conn.rollback();
                throw new Exception("Solde insuffisant pour effectuer ce virement ! (Solde disponible : " + 
                                    String.format("%.2f", compteExp.getSolde()) + " DZD, Montant demandé : " + 
                                    String.format("%.2f", montant) + " DZD)");
            }

            // 3. Débit du compte expéditeur
            double nouveauSoldeExp = compteExp.getSolde() - montant;
            compteDAO.mettreAJourSolde(idCompteExpediteur, nouveauSoldeExp);

            // 4. Crédit automatique du compte destinataire
            double nouveauSoldeDest = compteDest.getSolde() + montant;
            compteDAO.mettreAJourSolde(compteDest.getIdCompte(), nouveauSoldeDest);

            // 5. Enregistrement des mouvements dans l'historique des transactions
            String descExp = "Virement vers " + compteDest.getNumeroCompte() + (motif != null && !motif.trim().isEmpty() ? " - " + motif.trim() : "");
            Transaction txExp = new Transaction(idCompteExpediteur, "VIREMENT_ENVOYE", montant, nouveauSoldeExp, descExp);
            transactionDAO.enregistrerTransaction(txExp);

            String descDest = "Virement reçu de " + compteExp.getNumeroCompte() + (motif != null && !motif.trim().isEmpty() ? " - " + motif.trim() : "");
            Transaction txDest = new Transaction(compteDest.getIdCompte(), "VIREMENT_RECU", montant, nouveauSoldeDest, descDest);
            transactionDAO.enregistrerTransaction(txDest);

            // 6. Enregistrement dans la table virements
            Virement virement = new Virement(0, idCompteExpediteur, compteDest.getIdCompte(), 
                                             compteExp.getNumeroCompte(), compteDest.getNumeroCompte(), 
                                             null, null, montant, "VALIDE", motif, null);
            virementDAO.enregistrerVirement(virement, conn);

            // Validation atomique
            conn.commit();
            logAction("Virement de " + montant + " DZD validé avec succès.");
            return true;
        } catch (Exception e) {
            conn.rollback();
            logAction("Virement annulé (rollback) : " + e.getMessage());
            throw e;
        } finally {
            conn.setAutoCommit(initialAutoCommit);
        }
    }

    @Override
    public List<Virement> getVirementsRecus(int idCompte) throws RemoteException, Exception {
        logAction("Consultation des virements reçus pour compte ID: " + idCompte);
        return virementDAO.getVirementsRecus(idCompte);
    }

    @Override
    public List<Virement> getVirementsEnvoyes(int idCompte) throws RemoteException, Exception {
        logAction("Consultation des virements envoyés pour compte ID: " + idCompte);
        return virementDAO.getVirementsEnvoyes(idCompte);
    }

    @Override
    public List<Transaction> getHistoriqueTransactions(int idCompte) throws RemoteException, Exception {
        return getHistoriqueTransactionsFiltre(idCompte, "TOUS");
    }

    @Override
    public List<Transaction> getHistoriqueTransactionsFiltre(int idCompte, String filtre) throws RemoteException, Exception {
        logAction("Récupération de l'historique (filtre: " + filtre + ") pour compte ID: " + idCompte);
        return transactionDAO.getHistoriqueParCompteEtFiltre(idCompte, filtre);
    }

    @Override
    public List<TauxChange> getTousLesTauxChange() throws RemoteException, Exception {
        logAction("Consultation des taux de change");
        return tauxChangeDAO.getTousLesTaux();
    }

    @Override
    public double convertirDevise(double montant, String deviseSource, String deviseCible) throws RemoteException, Exception {
        if (deviseSource.equalsIgnoreCase(deviseCible)) {
            return montant;
        }
        double taux = tauxChangeDAO.getTaux(deviseSource, deviseCible);
        return montant * taux;
    }

    @Override
    public ResultatCredit simulerEtDemanderCredit(int idClient, int age, double salaire, double montantDemande) throws RemoteException, Exception {
        logAction("Évaluation de demande de crédit : Client #" + idClient + ", Âge: " + age + " ans, Salaire: " + salaire + " DZD, Montant: " + montantDemande + " DZD");

        // 1. Validation de base du montant
        if (montantDemande <= 0) {
            return ResultatCredit.refuser("Demande refusée : Le montant demandé doit être strictement supérieur à zéro.");
        }

        if (montantDemande > PLAFOND_CREDIT_MAX) {
            String motif = "Demande refusée : Le montant demandé (" + String.format("%,.2f DZD", montantDemande) + 
                           ") dépasse le plafond maximum de crédit aux particuliers fixé à " + String.format("%,.2f DZD", PLAFOND_CREDIT_MAX) + ".";
            creditDAO.enregistrerCredit(new Credit(0, idClient, montantDemande, 0, 0, TAUX_INTERET_ANNUEL, "REFUSE", motif, null));
            return ResultatCredit.refuser(motif);
        }

        // 2. Condition sur l'âge minimum
        if (age < AGE_MINIMUM) {
            String motif = "Demande refusée : L'âge du demandeur (" + age + " ans) est inférieur à l'âge minimum d'éligibilité fixé à " + AGE_MINIMUM + " ans.";
            creditDAO.enregistrerCredit(new Credit(0, idClient, montantDemande, 0, 0, TAUX_INTERET_ANNUEL, "REFUSE", motif, null));
            return ResultatCredit.refuser(motif);
        }

        // 3. Condition sur l'âge maximum (ex: demandeur âgé de 80 ans)
        if (age >= AGE_MAXIMUM_FIN_CREDIT) {
            String motif = "Demande refusée : L'âge du demandeur (" + age + " ans) dépasse l'âge limite légal d'octroi de crédit fixé à " + 
                           AGE_MAXIMUM_FIN_CREDIT + " ans (âge de départ à la retraite).";
            creditDAO.enregistrerCredit(new Credit(0, idClient, montantDemande, 0, 0, TAUX_INTERET_ANNUEL, "REFUSE", motif, null));
            return ResultatCredit.refuser(motif);
        }

        // 4. Condition sur le salaire minimum (ex: salaire de 20 000 DZD insuffisant)
        if (salaire < SEUIL_SALAIRE_MIN) {
            String motif = "Demande refusée : Le salaire mensuel déclaré (" + String.format("%,.2f DZD", salaire) + 
                           ") est inférieur au seuil minimum de solvabilité bancaire fixé à " + String.format("%,.2f DZD", SEUIL_SALAIRE_MIN) + ".";
            creditDAO.enregistrerCredit(new Credit(0, idClient, montantDemande, 0, 0, TAUX_INTERET_ANNUEL, "REFUSE", motif, null));
            return ResultatCredit.refuser(motif);
        }

        // 5. Calcul de la mensualité maximale autorisée (RÈGLE STRICTE : <= 30% du salaire)
        double mensualiteMaxAutorisee = salaire * RATIO_MAX_SALAIRE;

        // Détermination de la durée maximale autorisée par l'âge (en mois)
        int anneesRestantes = AGE_MAXIMUM_FIN_CREDIT - age;
        int dureeMaxAutoriseeMois = Math.min(84, anneesRestantes * 12); // Plafond standard max de 7 ans (84 mois)

        // Recherche d'une durée adaptée parmi les paliers classiques : 12, 24, 36, 48, 60, 72, 84 mois
        int[] echeancesPossibles = {12, 24, 36, 48, 60, 72, 84};
        int dureeChoisie = -1;
        double mensualiteCalculee = 0.0;
        double montantTotalRembourser = 0.0;

        for (int duree : echeancesPossibles) {
            if (duree <= dureeMaxAutoriseeMois) {
                // Formule de crédit bancaire simple :
                // Intérêt total = Montant * (TauxAnnuel / 100) * (Durée en années)
                double dureeAnnees = duree / 12.0;
                double interetTotal = montantDemande * (TAUX_INTERET_ANNUEL / 100.0) * dureeAnnees;
                double total = montantDemande + interetTotal;
                double mensualite = total / duree;

                // Vérification du respect impératif de la règle des 30% du salaire
                if (mensualite <= mensualiteMaxAutorisee) {
                    dureeChoisie = duree;
                    mensualiteCalculee = mensualite;
                    montantTotalRembourser = total;
                    break; // On choisit la durée la plus courte qui respecte la contrainte
                }
            }
        }

        // Si aucune durée ne permet d'avoir une mensualité <= 30% du salaire
        if (dureeChoisie == -1) {
            // Calcul de la mensualité minimale théorique avec la durée maximale possible
            double dureeMaxAnnees = dureeMaxAutoriseeMois / 12.0;
            double interetMin = montantDemande * (TAUX_INTERET_ANNUEL / 100.0) * dureeMaxAnnees;
            double mensualiteMinimale = (montantDemande + interetMin) / dureeMaxAutoriseeMois;

            String motif = "Demande refusée : Capacité de remboursement insuffisante. " +
                    "La mensualité minimale possible (" + String.format("%.2f", mensualiteMinimale) + " DZD sur " + dureeMaxAutoriseeMois + " mois) " +
                    "dépasse le plafond autorisé de 30% de votre salaire (" + String.format("%.2f", mensualiteMaxAutorisee) + " DZD/mois).";

            creditDAO.enregistrerCredit(new Credit(0, idClient, montantDemande, dureeMaxAutoriseeMois, mensualiteMinimale, TAUX_INTERET_ANNUEL, "REFUSE", motif, null));
            return ResultatCredit.refuser(motif);
        }

        // Cas d'ACCEPTATION : Calcul du tableau d'amortissement détaillé
        double ratioReel = (mensualiteCalculee / salaire) * 100.0;
        String motifAcceptation = "Dossier approuvé : Mensualité conforme respectant la limite de 30% du salaire.";

        // Génération du tableau d'amortissement
        List<EcheanceAmortissement> amortissements = new ArrayList<>();
        double capitalRestant = montantTotalRembourser;
        double partCapitalMois = montantDemande / dureeChoisie;
        double partInteretMois = (montantTotalRembourser - montantDemande) / dureeChoisie;

        for (int m = 1; m <= dureeChoisie; m++) {
            capitalRestant = Math.max(0.0, capitalRestant - mensualiteCalculee);
            amortissements.add(new EcheanceAmortissement(m, mensualiteCalculee, partCapitalMois, partInteretMois, capitalRestant));
        }

        Credit credit = new Credit(0, idClient, montantDemande, dureeChoisie, mensualiteCalculee, TAUX_INTERET_ANNUEL, "ACCORDE", motifAcceptation, null);
        creditDAO.enregistrerCredit(credit);

        logAction("Crédit ACCORDÉ pour client #" + idClient + " : " + dureeChoisie + " mois à " + String.format("%.2f", mensualiteCalculee) + " DZD/mois");

        return ResultatCredit.accorder(montantDemande, dureeChoisie, mensualiteCalculee, TAUX_INTERET_ANNUEL, montantTotalRembourser, ratioReel, motifAcceptation, amortissements);
    }

    @Override
    public List<Credit> getHistoriqueCredits(int idClient) throws RemoteException, Exception {
        logAction("Consultation de l'historique des crédits pour client ID: " + idClient);
        return creditDAO.getCreditsParClient(idClient);
    }
}
