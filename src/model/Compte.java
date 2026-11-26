package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant un compte bancaire.
 * Implémente Serializable pour l'échange d'objets via RMI.
 */
public class Compte implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idCompte;
    private String numeroCompte;
    private double solde;
    private String typeCompte;
    private int idClient;
    private Timestamp dateOuverture;

    public Compte() {}

    public Compte(int idCompte, String numeroCompte, double solde, String typeCompte, int idClient, Timestamp dateOuverture) {
        this.idCompte = idCompte;
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.typeCompte = typeCompte;
        this.idClient = idClient;
        this.dateOuverture = dateOuverture;
    }

    public Compte(String numeroCompte, double solde, String typeCompte, int idClient) {
        this.numeroCompte = numeroCompte;
        this.solde = solde;
        this.typeCompte = typeCompte;
        this.idClient = idClient;
    }

    // Getters et Setters
    public int getIdCompte() {
        return idCompte;
    }

    public void setIdCompte(int idCompte) {
        this.idCompte = idCompte;
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }

    public String getTypeCompte() {
        return typeCompte;
    }

    public void setTypeCompte(String typeCompte) {
        this.typeCompte = typeCompte;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public Timestamp getDateOuverture() {
        return dateOuverture;
    }

    public void setDateOuverture(Timestamp dateOuverture) {
        this.dateOuverture = dateOuverture;
    }

    @Override
    public String toString() {
        return "Compte [N°=" + numeroCompte + ", Solde=" + solde + " DZD, Type=" + typeCompte + "]";
    }
}
