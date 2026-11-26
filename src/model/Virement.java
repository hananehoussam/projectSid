package model;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * Modèle représentant un virement bancaire entre deux comptes.
 * Implémente Serializable pour transiter via RMI.
 */
public class Virement implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idVirement;
    private int idCompteExpediteur;
    private int idCompteDestinataire;
    private String numeroCompteExpediteur;
    private String numeroCompteDestinataire;
    private String nomExpediteur;
    private String nomDestinataire;
    private double montant;
    private String statut; // "VALIDE", "REFUSE"
    private String motif;
    private Timestamp dateVirement;

    public Virement() {}

    public Virement(int idVirement, int idCompteExpediteur, int idCompteDestinataire, 
                    String numeroCompteExpediteur, String numeroCompteDestinataire,
                    String nomExpediteur, String nomDestinataire, 
                    double montant, String statut, String motif, Timestamp dateVirement) {
        this.idVirement = idVirement;
        this.idCompteExpediteur = idCompteExpediteur;
        this.idCompteDestinataire = idCompteDestinataire;
        this.numeroCompteExpediteur = numeroCompteExpediteur;
        this.numeroCompteDestinataire = numeroCompteDestinataire;
        this.nomExpediteur = nomExpediteur;
        this.nomDestinataire = nomDestinataire;
        this.montant = montant;
        this.statut = statut;
        this.motif = motif;
        this.dateVirement = dateVirement;
    }

    public int getIdVirement() {
        return idVirement;
    }

    public void setIdVirement(int idVirement) {
        this.idVirement = idVirement;
    }

    public int getIdCompteExpediteur() {
        return idCompteExpediteur;
    }

    public void setIdCompteExpediteur(int idCompteExpediteur) {
        this.idCompteExpediteur = idCompteExpediteur;
    }

    public int getIdCompteDestinataire() {
        return idCompteDestinataire;
    }

    public void setIdCompteDestinataire(int idCompteDestinataire) {
        this.idCompteDestinataire = idCompteDestinataire;
    }

    public String getNumeroCompteExpediteur() {
        return numeroCompteExpediteur;
    }

    public void setNumeroCompteExpediteur(String numeroCompteExpediteur) {
        this.numeroCompteExpediteur = numeroCompteExpediteur;
    }

    public String getNumeroCompteDestinataire() {
        return numeroCompteDestinataire;
    }

    public void setNumeroCompteDestinataire(String numeroCompteDestinataire) {
        this.numeroCompteDestinataire = numeroCompteDestinataire;
    }

    public String getNomExpediteur() {
        return nomExpediteur;
    }

    public void setNomExpediteur(String nomExpediteur) {
        this.nomExpediteur = nomExpediteur;
    }

    public String getNomDestinataire() {
        return nomDestinataire;
    }

    public void setNomDestinataire(String nomDestinataire) {
        this.nomDestinataire = nomDestinataire;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public Timestamp getDateVirement() {
        return dateVirement;
    }

    public void setDateVirement(Timestamp dateVirement) {
        this.dateVirement = dateVirement;
    }
}
