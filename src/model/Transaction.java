package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant une transaction bancaire (Dépôt ou Retrait).
 */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idTransaction;
    private int idCompte;
    private String typeOperation; // "DEPOT" ou "RETRAIT"
    private double montant;
    private double soldeApres;
    private String description;
    private Timestamp dateTransaction;

    public Transaction() {}

    public Transaction(int idTransaction, int idCompte, String typeOperation, double montant, double soldeApres, String description, Timestamp dateTransaction) {
        this.idTransaction = idTransaction;
        this.idCompte = idCompte;
        this.typeOperation = typeOperation;
        this.montant = montant;
        this.soldeApres = soldeApres;
        this.description = description;
        this.dateTransaction = dateTransaction;
    }

    public Transaction(int idCompte, String typeOperation, double montant, double soldeApres, String description) {
        this.idCompte = idCompte;
        this.typeOperation = typeOperation;
        this.montant = montant;
        this.soldeApres = soldeApres;
        this.description = description;
    }

    public int getIdTransaction() {
        return idTransaction;
    }

    public void setIdTransaction(int idTransaction) {
        this.idTransaction = idTransaction;
    }

    public int getIdCompte() {
        return idCompte;
    }

    public void setIdCompte(int idCompte) {
        this.idCompte = idCompte;
    }

    public String getTypeOperation() {
        return typeOperation;
    }

    public void setTypeOperation(String typeOperation) {
        this.typeOperation = typeOperation;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public double getSoldeApres() {
        return soldeApres;
    }

    public void setSoldeApres(double soldeApres) {
        this.soldeApres = soldeApres;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getDateTransaction() {
        return dateTransaction;
    }

    public void setDateTransaction(Timestamp dateTransaction) {
        this.dateTransaction = dateTransaction;
    }

    @Override
    public String toString() {
        return "Transaction [Type=" + typeOperation + ", Montant=" + montant + " DZD, Date=" + dateTransaction + "]";
    }
}
